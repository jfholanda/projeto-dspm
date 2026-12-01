package br.ufrn.revysa

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.presentation.StudyViewModel
import br.ufrn.revysa.presentation.collectAsPlatformState
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ReaderRoute(
    route: Reader,
    navigate: (Any) -> Unit,
) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    val chapterLoad by viewModel.readerChapter.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { snapshot ->
        LaunchedEffect(route.id, route.chapter) {
            viewModel.addMaterial(route.id)
            viewModel.loadReaderChapter(route.id, route.chapter)
        }
        val material = viewModel.material(route.id)
        val reference = ChapterReference(route.id, route.chapter)
        val chapterLoadMatches = chapterLoad.materialId == route.id && chapterLoad.chapterIndex == route.chapter
        ReaderScreen(
            ReaderUiState(
                material?.title.orEmpty(),
                if (chapterLoadMatches) {
                    chapterLoad.chapter ?: material?.chapters?.getOrNull(route.chapter)
                } else {
                    material?.chapters?.getOrNull(
                        route.chapter,
                    )
                },
                reference in snapshot.highlights,
                reference in snapshot.readChapters,
                loading = !chapterLoadMatches || chapterLoad.loading,
                loadError = if (chapterLoadMatches) chapterLoad.error else null,
                attribution = material?.description,
                nextChapterTitle = material?.chapters?.getOrNull(route.chapter + 1)?.title,
            ),
            onHighlight = { viewModel.toggleHighlight(route.id, route.chapter) },
            onNotes = { navigate(Notes(route.id, route.chapter)) },
            onCreateCard = { navigate(CreateCard(route.id, route.chapter)) },
            onRead = { viewModel.markChapterRead(route.id, route.chapter) },
            onRetryChapter = { viewModel.loadReaderChapter(route.id, route.chapter) },
            onNextChapter = { navigate(Reader(route.id, route.chapter + 1)) },
            onQuiz = { navigate(Quiz(route.id)) },
            onHighlightSelection = { selectedText ->
                if (selectedText.isNotBlank()) viewModel.saveNote(route.id, route.chapter, "Destaque: $selectedText")
            },
        )
    }
}

@Composable
internal fun NotesRoute(route: Notes) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    val draft by viewModel.noteDraft.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { snapshot ->
        val chapter = viewModel.material(route.id)?.chapters?.getOrNull(route.chapter)
        val reference = ChapterReference(route.id, route.chapter)
        NotesScreen(
            NotesUiState(
                chapter?.title,
                if (reference in snapshot.highlights) chapter?.keyIdea?.takeIf { it.isNotBlank() } ?: chapter?.title else null,
                draft.text,
                draft.error,
                snapshot.notes.filter { it.materialId == route.id && it.chapter == route.chapter }.map { it.text },
            ),
            onNote = viewModel::onNoteChanged,
            onSave = { if (chapter != null) viewModel.saveNoteDraft(route.id, route.chapter) },
        )
    }
}

@Composable
internal fun CreateCardRoute(
    route: CreateCard,
    onSaved: () -> Unit,
) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    val draft by viewModel.cardDraft.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) {
        val chapter = viewModel.material(route.id)?.chapters?.getOrNull(route.chapter)
        CreateCardScreen(
            CardFormUiState(chapter?.title, draft.question, draft.answer, draft.errors),
            onQuestion = viewModel::onCardQuestionChanged,
            onAnswer = viewModel::onCardAnswerChanged,
            onSave = {
                if (chapter != null) viewModel.saveCardDraft(route.id, route.chapter, onSaved)
            },
        )
    }
}
