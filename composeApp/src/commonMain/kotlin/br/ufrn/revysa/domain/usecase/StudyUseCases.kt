package br.ufrn.revysa.domain.usecase

import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.domain.model.HomePrimaryAction
import br.ufrn.revysa.domain.model.ReviewRating
import br.ufrn.revysa.domain.model.StudyCard
import br.ufrn.revysa.domain.model.StudyHomeSummary
import br.ufrn.revysa.domain.model.StudyMaterial
import br.ufrn.revysa.domain.model.StudyNote
import br.ufrn.revysa.domain.model.StudyReadingSuggestion
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow

internal fun interface EpochClock {
    fun nowMillis(): Long
}

@Suppress("TooManyFunctions")
internal class StudyUseCases(
    private val repository: StudyRepository,
    private val clock: EpochClock,
) {
    fun observeStudy(): Flow<StudySnapshot> = repository.observeStudy()

    fun observeCatalog(): Flow<CatalogState> = repository.observeCatalog()

    suspend fun refreshCatalog() = repository.refreshCatalog()

    fun allMaterials(): List<StudyMaterial> = repository.allMaterials()

    fun libraryMaterials(
        snapshot: StudySnapshot,
        query: String,
        explore: Boolean,
    ): List<StudyMaterial> =
        repository.allMaterials().filter { material ->
            (explore || material.id in snapshot.savedMaterialIds) &&
                (material.title.contains(query, ignoreCase = true) || material.subject.contains(query, ignoreCase = true))
        }

    fun progress(
        snapshot: StudySnapshot,
        material: StudyMaterial,
    ): Float {
        val readCount = snapshot.readChapters.count { it.materialId == material.id }
        return if (material.chapters.isEmpty()) 0f else readCount.toFloat() / material.chapters.size
    }

    fun material(id: String): StudyMaterial? = repository.findMaterial(id)

    suspend fun loadChapter(
        materialId: String,
        chapter: Int,
    ): Chapter? = repository.loadChapter(materialId, chapter)

    suspend fun addMaterial(id: String) = repository.addMaterial(id)

    suspend fun markChapterRead(
        materialId: String,
        chapter: Int,
    ) = repository.markChapterRead(ChapterReference(materialId, chapter))

    suspend fun toggleHighlight(
        materialId: String,
        chapter: Int,
    ) = repository.toggleHighlight(ChapterReference(materialId, chapter))

    suspend fun saveNote(
        materialId: String,
        chapter: Int,
        text: String,
    ) {
        if (text.isNotBlank() && material(materialId)?.chapters?.getOrNull(chapter) != null) {
            repository.saveNote(StudyNote(materialId, chapter, text.trim()))
        }
    }

    suspend fun createCard(
        materialId: String,
        chapter: Int,
        question: String,
        answer: String,
    ): Boolean {
        if (!canCreateCard(materialId, chapter, question, answer)) return false
        repository.createCard(StudyCard(materialId, chapter, question.trim(), answer.trim()))
        return true
    }

    fun canCreateCard(
        materialId: String,
        chapter: Int,
        question: String,
        answer: String,
    ): Boolean = question.isNotBlank() && answer.isNotBlank() && material(materialId)?.chapters?.getOrNull(chapter) != null

    fun canSubmitQuiz(
        materialId: String,
        selectedAnswer: Int,
    ): Boolean = material(materialId)?.answers?.indices?.contains(selectedAnswer) == true

    suspend fun submitQuiz(
        materialId: String,
        selectedAnswer: Int,
    ): Boolean? {
        val material = material(materialId)
        if (material == null || selectedAnswer !in material.answers.indices) return null
        val isCorrect = selectedAnswer == material.correctAnswerIndex
        repository.submitQuiz(materialId, isCorrect)
        return isCorrect
    }

    fun reviewDueCards(snapshot: StudySnapshot = repository.currentStudy()): List<StudyCard> {
        val now = clock.nowMillis()
        return snapshot.cards.filter { it.nextReviewAtEpochMillis <= now }
    }

    fun homeSummary(snapshot: StudySnapshot): StudyHomeSummary {
        val dueReviewCount = reviewDueCards(snapshot).size
        val nextReading =
            snapshot.savedMaterialIds.firstNotNullOfOrNull { materialId ->
                val material = repository.findMaterial(materialId) ?: return@firstNotNullOfOrNull null
                val chapterIndex =
                    material.chapters.indices.firstOrNull { chapter ->
                        ChapterReference(materialId, chapter) !in snapshot.readChapters
                    } ?: return@firstNotNullOfOrNull null
                val readCount = snapshot.readChapters.count { it.materialId == materialId }
                StudyReadingSuggestion(
                    materialId,
                    chapterIndex,
                    material.title,
                    material.chapters[chapterIndex].title,
                    if (material.chapters.isEmpty()) 0f else readCount.toFloat() / material.chapters.size,
                )
            }
        val primaryAction =
            when {
                dueReviewCount > 0 -> HomePrimaryAction.REVIEW
                nextReading != null -> HomePrimaryAction.CONTINUE_READING
                else -> HomePrimaryAction.EXPLORE_CATALOG
            }
        return StudyHomeSummary(dueReviewCount, nextReading, primaryAction)
    }

    suspend fun recordReview(
        cardId: String,
        rating: ReviewRating,
    ) {
        val previousInterval = repository.currentStudy().cards.firstOrNull { it.id == cardId }?.intervalDays ?: return
        val reviewedAt = clock.nowMillis()
        val interval = nextReviewIntervalDays(previousInterval, rating)
        val dueAt = reviewedAt + (interval * MILLIS_PER_DAY).toLong()
        repository.scheduleCardReview(cardId, interval, dueAt)
    }
}

internal fun nextReviewIntervalDays(
    previousIntervalDays: Double,
    rating: ReviewRating,
): Double =
    when (rating) {
        ReviewRating.AGAIN -> INITIAL_INTERVAL_DAYS
        ReviewRating.HARD -> (previousIntervalDays.takeIf { it > 0.0 } ?: INITIAL_INTERVAL_DAYS) * HARD_MULTIPLIER
        ReviewRating.GOOD -> (previousIntervalDays.takeIf { it > 0.0 } ?: INITIAL_INTERVAL_DAYS) * GOOD_MULTIPLIER
        ReviewRating.EASY -> (previousIntervalDays.takeIf { it > 0.0 } ?: INITIAL_INTERVAL_DAYS) * EASY_MULTIPLIER
    }

private const val INITIAL_INTERVAL_DAYS = 1.0
private const val HARD_MULTIPLIER = 1.5
private const val GOOD_MULTIPLIER = 2.0
private const val EASY_MULTIPLIER = 3.0
private const val MILLIS_PER_DAY = 86_400_000.0
