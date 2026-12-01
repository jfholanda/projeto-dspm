package br.ufrn.revysa.domain.repository

import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.domain.model.StudyCard
import br.ufrn.revysa.domain.model.StudyMaterial
import br.ufrn.revysa.domain.model.StudyNote
import br.ufrn.revysa.domain.model.StudySnapshot
import kotlinx.coroutines.flow.Flow

@Suppress("TooManyFunctions")
internal interface StudyRepository {
    fun observeStudy(): Flow<StudySnapshot>

    fun observeCatalog(): Flow<CatalogState>

    suspend fun refreshCatalog()

    fun currentStudy(): StudySnapshot

    fun findMaterial(id: String): StudyMaterial?

    suspend fun loadChapter(
        materialId: String,
        chapter: Int,
    ): Chapter? = findMaterial(materialId)?.chapters?.getOrNull(chapter)

    fun allMaterials(): List<StudyMaterial>

    suspend fun addMaterial(id: String)

    suspend fun markChapterRead(reference: ChapterReference)

    suspend fun toggleHighlight(reference: ChapterReference)

    suspend fun saveNote(note: StudyNote)

    suspend fun createCard(card: StudyCard)

    suspend fun submitQuiz(
        materialId: String,
        correct: Boolean,
    )

    suspend fun scheduleCardReview(
        cardId: String,
        intervalDays: Double,
        nextReviewAtEpochMillis: Long,
    )
}
