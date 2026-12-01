package br.ufrn.revysa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufrn.revysa.domain.model.CatalogError
import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ReviewRating
import br.ufrn.revysa.domain.model.StudyHomeSummary
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.usecase.StudyUseCases
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>

    data class Error(val message: String) : UiState<Nothing>

    data class Empty<T>(val value: T) : UiState<T>

    data class Success<T>(val value: T, val isStale: Boolean = false) : UiState<T>
}

internal data class ReviewSessionState(
    val cards: List<br.ufrn.revysa.domain.model.StudyCard>,
    val index: Int = 0,
    val revealed: Boolean = false,
)

internal data class QuizSessionState(
    val selectedAnswer: Int = -1,
    val submitted: Boolean = false,
    val isCorrect: Boolean? = null,
)

internal data class NoteDraftState(val text: String = "", val error: String? = null)

internal data class ReaderChapterLoadState(
    val materialId: String = "",
    val chapterIndex: Int = -1,
    val chapter: Chapter? = null,
    val loading: Boolean = false,
    val error: String? = null,
)

internal data class CardDraftState(
    val question: String = "",
    val answer: String = "",
    val attempted: Boolean = false,
) {
    val errors: Pair<String?, String?>
        get() =
            if (attempted) {
                (if (question.isBlank()) "Informe a pergunta." else null) to
                    (if (answer.isBlank()) "Informe a resposta." else null)
            } else {
                null to null
            }
}

@OptIn(ExperimentalCoroutinesApi::class)
@Suppress("TooManyFunctions")
internal class StudyViewModel(private val useCases: StudyUseCases) : ViewModel() {
    private val retryRequests = MutableStateFlow(0)
    private var readerRequestId = 0
    private val mutableReviewSession = MutableStateFlow(ReviewSessionState(useCases.reviewDueCards()))
    private val mutableQuizSession = MutableStateFlow(QuizSessionState())
    private val mutableNoteDraft = MutableStateFlow(NoteDraftState())
    private val mutableCardDraft = MutableStateFlow(CardDraftState())
    private val mutableReaderChapter = MutableStateFlow(ReaderChapterLoadState())

    val reviewSession = mutableReviewSession.asStateFlow()
    val quizSession = mutableQuizSession.asStateFlow()
    val noteDraft = mutableNoteDraft.asStateFlow()
    val cardDraft = mutableCardDraft.asStateFlow()
    val readerChapter = mutableReaderChapter.asStateFlow()

    val state =
        retryRequests
            .flatMapLatest {
                combine(useCases.observeStudy(), useCases.observeCatalog()) { snapshot, catalog ->
                    when (catalog) {
                        CatalogState.Loading -> UiState.Loading
                        CatalogState.Empty -> UiState.Empty(snapshot)
                        is CatalogState.Success ->
                            if (snapshot.savedMaterialIds.isEmpty() && snapshot.cards.isEmpty()) {
                                UiState.Empty(snapshot)
                            } else {
                                UiState.Success(snapshot, catalog.isStale)
                            }
                        is CatalogState.Error -> UiState.Error(catalog.reason.message())
                    }
                }.onStart { emit(UiState.Loading) }
                    .catch { emit(UiState.Error(it.message ?: "Não foi possível carregar os dados.")) }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)

    fun retry() {
        retryRequests.update { it + 1 }
        viewModelScope.launch { useCases.refreshCatalog() }
    }

    fun materials() = useCases.allMaterials()

    fun libraryMaterials(
        snapshot: StudySnapshot,
        query: String,
        explore: Boolean,
    ) = useCases.libraryMaterials(snapshot, query, explore)

    fun progress(
        snapshot: StudySnapshot,
        material: br.ufrn.revysa.domain.model.StudyMaterial,
    ) = useCases.progress(snapshot, material)

    fun material(id: String) = useCases.material(id)

    fun loadReaderChapter(
        materialId: String,
        chapterIndex: Int,
    ) {
        val current = mutableReaderChapter.value
        if (current.materialId == materialId && current.chapterIndex == chapterIndex && current.loading) return
        val requestId = ++readerRequestId
        mutableReaderChapter.value = ReaderChapterLoadState(materialId, chapterIndex, loading = true)
        viewModelScope.launch {
            try {
                val chapter = useCases.loadChapter(materialId, chapterIndex)
                if (requestId != readerRequestId) return@launch
                mutableReaderChapter.value =
                    if (chapter == null) {
                        ReaderChapterLoadState(materialId, chapterIndex, error = "Este capítulo não está disponível.")
                    } else {
                        ReaderChapterLoadState(materialId, chapterIndex, chapter = chapter)
                    }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (requestId != readerRequestId) return@launch
                mutableReaderChapter.value =
                    ReaderChapterLoadState(
                        materialId,
                        chapterIndex,
                        error = "Não foi possível carregar o capítulo da fonte oficial. Verifique a conexão e tente novamente.",
                    )
            }
        }
    }

    fun addMaterial(id: String) {
        viewModelScope.launch { useCases.addMaterial(id) }
    }

    fun markChapterRead(
        materialId: String,
        chapter: Int,
    ) {
        viewModelScope.launch { useCases.markChapterRead(materialId, chapter) }
    }

    fun toggleHighlight(
        materialId: String,
        chapter: Int,
    ) {
        viewModelScope.launch { useCases.toggleHighlight(materialId, chapter) }
    }

    fun saveNote(
        materialId: String,
        chapter: Int,
        text: String,
    ) {
        viewModelScope.launch { useCases.saveNote(materialId, chapter, text) }
    }

    fun createCard(
        materialId: String,
        chapter: Int,
        question: String,
        answer: String,
        onCreated: () -> Unit = {},
    ): Boolean {
        if (!useCases.canCreateCard(materialId, chapter, question, answer)) return false
        viewModelScope.launch {
            if (useCases.createCard(materialId, chapter, question, answer)) onCreated()
        }
        return true
    }

    fun onCardQuestionChanged(question: String) {
        mutableCardDraft.update { it.copy(question = question) }
    }

    fun onCardAnswerChanged(answer: String) {
        mutableCardDraft.update { it.copy(answer = answer) }
    }

    fun saveCardDraft(
        materialId: String,
        chapter: Int,
        onCreated: () -> Unit,
    ): Boolean {
        val draft = mutableCardDraft.value.copy(attempted = true)
        mutableCardDraft.value = draft
        if (!useCases.canCreateCard(materialId, chapter, draft.question, draft.answer)) return false
        viewModelScope.launch {
            if (useCases.createCard(materialId, chapter, draft.question, draft.answer)) {
                mutableCardDraft.value = CardDraftState()
                onCreated()
            }
        }
        return true
    }

    fun onNoteChanged(text: String) {
        mutableNoteDraft.value = NoteDraftState(text)
    }

    fun saveNoteDraft(
        materialId: String,
        chapter: Int,
    ): Boolean {
        val text = mutableNoteDraft.value.text
        if (text.isBlank()) {
            mutableNoteDraft.value = mutableNoteDraft.value.copy(error = "Escreva uma nota antes de salvar.")
            return false
        }
        mutableNoteDraft.value = NoteDraftState()
        saveNote(materialId, chapter, text)
        return true
    }

    fun revealReviewAnswer() {
        mutableReviewSession.update { it.copy(revealed = true) }
    }

    fun rateCurrentReview(rating: ReviewRating) {
        val current = mutableReviewSession.value
        val card = current.cards.getOrNull(current.index) ?: return
        if (!current.revealed) return
        recordReview(card.id, rating)
        mutableReviewSession.value = current.copy(index = current.index + 1, revealed = false)
    }

    fun restartReview() {
        mutableReviewSession.value = ReviewSessionState(useCases.reviewDueCards())
    }

    fun onQuizAnswerSelected(selectedAnswer: Int) {
        mutableQuizSession.update { if (it.submitted) it else it.copy(selectedAnswer = selectedAnswer) }
    }

    fun submitQuizSession(materialId: String) {
        val current = mutableQuizSession.value
        if (current.submitted || !useCases.canSubmitQuiz(materialId, current.selectedAnswer)) return
        val correct = useCases.material(materialId)?.correctAnswerIndex == current.selectedAnswer
        mutableQuizSession.value = current.copy(submitted = true, isCorrect = correct)
        viewModelScope.launch { useCases.submitQuiz(materialId, current.selectedAnswer) }
    }

    fun resetQuizSession() {
        mutableQuizSession.value = QuizSessionState()
    }

    fun submitQuiz(
        materialId: String,
        selectedAnswer: Int,
    ): Boolean? {
        if (!useCases.canSubmitQuiz(materialId, selectedAnswer)) return null
        viewModelScope.launch { useCases.submitQuiz(materialId, selectedAnswer) }
        return useCases.material(materialId)?.let { selectedAnswer == it.correctAnswerIndex }
    }

    fun dueCards() = useCases.reviewDueCards()

    fun homeSummary(snapshot: StudySnapshot): StudyHomeSummary = useCases.homeSummary(snapshot)

    fun recordReview(
        cardId: String,
        rating: ReviewRating,
    ) {
        viewModelScope.launch { useCases.recordReview(cardId, rating) }
    }
}

private fun CatalogError.message(): String =
    when (this) {
        CatalogError.NO_CONNECTION -> "Sem conexão e sem catálogo salvo. Conecte-se e tente novamente."
        CatalogError.INVALID_RESPONSE -> "A resposta do catálogo é inválida. Tente novamente mais tarde."
    }
