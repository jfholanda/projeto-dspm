package br.ufrn.revysa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hrm.markdown.renderer.Markdown
import com.hrm.markdown.renderer.MarkdownComponents

@Composable
internal fun ReaderScreen(
    state: ReaderUiState,
    onHighlight: () -> Unit,
    onNotes: () -> Unit,
    onCreateCard: () -> Unit,
    onRead: () -> Unit,
    onRetryChapter: () -> Unit = {},
    onNextChapter: () -> Unit = {},
    onQuiz: () -> Unit = {},
    onHighlightSelection: (String) -> Unit = {},
) {
    val chapter = state.chapter
    when {
        state.loading ->
            Screen(chapter?.title ?: "Carregando capítulo") {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        state.loadError != null ->
            Screen(chapter?.title ?: "Capítulo indisponível") {
                item { EmptyMessage(state.loadError) }
                item { Action("Tentar novamente", "retry-chapter", onClick = onRetryChapter) }
            }
        chapter == null ->
            Screen("Capítulo indisponível") {
                item { EmptyMessage("Volte à biblioteca e escolha um capítulo disponível.") }
            }
        else ->
            ReaderChapterContent(
                state = state,
                chapter = chapter,
                onHighlight = onHighlight,
                onNotes = onNotes,
                onCreateCard = onCreateCard,
                onRead = onRead,
                onNextChapter = onNextChapter,
                onQuiz = onQuiz,
                onHighlightSelection = onHighlightSelection,
            )
    }
}

@Composable
private fun ReaderChapterContent(
    state: ReaderUiState,
    chapter: Chapter,
    onHighlight: () -> Unit,
    onNotes: () -> Unit,
    onCreateCard: () -> Unit,
    onRead: () -> Unit,
    onNextChapter: () -> Unit,
    onQuiz: () -> Unit,
    onHighlightSelection: (String) -> Unit,
) {
    val contentBlocks = remember(chapter.text) { splitMarkdownIntoLazyBlocks(chapter.text) }
    var selectionSaved by remember(chapter.text) { mutableStateOf(false) }
    Screen(
        chapter.title,
        bottomBar = {
            Column {
                if (selectionSaved) {
                    Text(
                        "Trecho salvo em Notas.",
                        color = MaterialTheme.colorScheme.primary,
                        modifier =
                            Modifier
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                ReaderActionBar(
                    highlighted = state.highlighted,
                    read = state.read,
                    hasNext = state.nextChapterTitle != null,
                    onHighlight = onHighlight,
                    onNotes = onNotes,
                    onCreateCard = onCreateCard,
                    onQuiz = onQuiz,
                    onRead = onRead,
                    onNext = onNextChapter,
                )
            }
        },
    ) {
        item { Text(state.materialTitle, style = MaterialTheme.typography.labelLarge) }
        state.attribution?.takeIf { chapter.loadsFromSource }?.let { item { Text(it, style = MaterialTheme.typography.bodySmall) } }
        contentBlocks.forEachIndexed { index, block ->
            item(key = "chapter-block-$index") {
                Markdown(
                    markdown = block,
                    modifier = Modifier.fillMaxWidth(),
                    enableScroll = false,
                    components =
                        MarkdownComponents(
                            selectionToolbar = { selection, actions ->
                                if (selection.text.isNotBlank()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(
                                            onClick = {
                                                onHighlightSelection(selection.text.trim())
                                                selectionSaved = true
                                                actions.dismiss()
                                            },
                                        ) { Text("Destacar") }
                                        TextButton(onClick = actions::copySelection) { Text("Copiar") }
                                    }
                                }
                            },
                        ),
                )
            }
        }
        if (chapter.keyIdea.isNotBlank()) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ideia-chave", style = MaterialTheme.typography.titleMedium)
                        Text(chapter.keyIdea, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }
        if (state.read) item { Text("Leitura registrada.", modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        state.nextChapterTitle?.let { nextTitle ->
            item {
                Action("Próxima seção: $nextTitle", "next-section", onClick = onNextChapter)
            }
        }
    }
}

@Composable
private fun ReaderActionBar(
    highlighted: Boolean,
    read: Boolean,
    hasNext: Boolean,
    onHighlight: () -> Unit,
    onNotes: () -> Unit,
    onCreateCard: () -> Unit,
    onQuiz: () -> Unit,
    onRead: () -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onHighlight, modifier = Modifier.weight(1f).testTag("highlight")) {
                Text(if (highlighted) "Marcado" else "Marcar seção")
            }
            TextButton(onClick = onNotes, modifier = Modifier.weight(1f).testTag("open-notes")) { Text("Notas") }
            TextButton(onClick = onCreateCard, modifier = Modifier.weight(1f).testTag("create-card")) { Text("Flashcard") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onQuiz, modifier = Modifier.weight(1f).testTag("open-quiz")) { Text("Quiz") }
            TextButton(onClick = onRead, enabled = !read, modifier = Modifier.weight(1f).testTag("mark-read")) {
                Text(if (read) "Lida" else "Marcar lida")
            }
            if (hasNext) {
                TextButton(onClick = onNext, modifier = Modifier.weight(1f).testTag("next-section")) { Text("Próxima →") }
            } else {
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            }
        }
    }
}

private const val FENCE_MARKER_LENGTH = 3
private val DISPLAY_DOLLAR_REGEX = Regex("\\$\\$")

private class MarkdownBlockState {
    var fence: String? = null
    var inDisplayMath = false
    var inMathEnvironment = false

    val isInsideProtectedBlock: Boolean
        get() = fence != null || inDisplayMath || inMathEnvironment

    fun update(trimmed: String) {
        updateFence(trimmed)
        if (fence == null) updateMathState(trimmed)
    }

    private fun updateFence(trimmed: String) {
        val marker = trimmed.takeIf { it.startsWith("```") || it.startsWith("~~~") }?.take(FENCE_MARKER_LENGTH)
        fence =
            when {
                fence == null && marker != null -> marker
                fence != null && marker == fence -> null
                else -> fence
            }
    }

    private fun updateMathState(trimmed: String) {
        if (trimmed == "\\[") inDisplayMath = true
        if (trimmed == "\\]") inDisplayMath = false
        if (trimmed.startsWith("\\begin{") && !trimmed.contains("\\end{")) inMathEnvironment = true
        if (trimmed.startsWith("\\end{")) inMathEnvironment = false
        if (DISPLAY_DOLLAR_REGEX.findAll(trimmed).count() == 1) inDisplayMath = !inDisplayMath
    }
}

private fun splitMarkdownIntoLazyBlocks(
    markdown: String,
    maxBlockLength: Int = 1800,
): List<String> {
    val paragraphs = splitMarkdownParagraphs(markdown)
    return groupParagraphsIntoBlocks(paragraphs, maxBlockLength).ifEmpty { listOf(markdown) }
}

private fun splitMarkdownParagraphs(markdown: String): List<String> {
    val paragraphs = mutableListOf<String>()
    val currentParagraph = StringBuilder()
    val state = MarkdownBlockState()

    markdown.lines().forEach { line ->
        val trimmed = line.trim()
        state.update(trimmed)
        if (trimmed.isEmpty() && !state.isInsideProtectedBlock) {
            val paragraph = currentParagraph.toString().trim()
            if (paragraph.isNotEmpty()) paragraphs += paragraph
            currentParagraph.clear()
        } else {
            if (currentParagraph.isNotEmpty()) currentParagraph.append('\n')
            currentParagraph.append(line)
        }
    }
    val trailing = currentParagraph.toString().trim()
    if (trailing.isNotEmpty()) paragraphs += trailing
    return paragraphs
}

private fun groupParagraphsIntoBlocks(
    paragraphs: List<String>,
    maxBlockLength: Int,
): List<String> {
    val blocks = mutableListOf<String>()
    val currentBlock = StringBuilder()
    paragraphs.forEach { paragraph ->
        val exceedsLimit = currentBlock.length + paragraph.length + 2 > maxBlockLength
        if (currentBlock.isNotEmpty() && exceedsLimit) {
            blocks += currentBlock.toString()
            currentBlock.clear()
        }
        if (currentBlock.isNotEmpty()) currentBlock.append("\n\n")
        currentBlock.append(paragraph)
    }
    if (currentBlock.isNotEmpty()) blocks += currentBlock.toString()
    return blocks
}

@Composable
internal fun NotesScreen(
    state: NotesUiState,
    onNote: (String) -> Unit,
    onSave: () -> Unit,
) {
    Screen("Destaques e notas") {
        if (state.chapterTitle == null) {
            item { EmptyMessage("Capítulo não encontrado.") }
        } else {
            item { Text(state.chapterTitle.orEmpty()) }
            item {
                Text(state.highlight ?: "Nenhum destaque neste capítulo.")
            }
            item {
                OutlinedTextField(
                    value = state.note,
                    onValueChange = onNote,
                    label = { Text("Sua nota") },
                    isError = state.error != null,
                    supportingText = { state.error?.let { Text(it) } },
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                        ),
                    modifier = Modifier.fillMaxWidth().testTag("note"),
                )
            }
            item {
                Action("Salvar nota", "save-note", onClick = onSave)
            }
            if (state.notes.isEmpty()) item { EmptyMessage("Nenhuma nota ainda. Registre sua primeira ideia.") }
            items(state.notes) { Text(it, modifier = Modifier.testTag("saved-note")) }
        }
    }
}

@Composable
internal fun CreateCardScreen(
    state: CardFormUiState,
    onQuestion: (String) -> Unit,
    onAnswer: (String) -> Unit,
    onSave: () -> Unit,
) {
    Screen("Criar flashcard") {
        if (state.chapterTitle == null) {
            item { EmptyMessage("Capítulo não encontrado.") }
        } else {
            item { Text("Vinculado ao capítulo: ${state.chapterTitle}") }
            item {
                OutlinedTextField(
                    value = state.question,
                    onValueChange = onQuestion,
                    label = { Text("Pergunta") },
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                        ),
                    isError = state.errors.first != null,
                    supportingText = { state.errors.first?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth().testTag("question"),
                )
            }
            item {
                OutlinedTextField(
                    value = state.answer,
                    onValueChange = onAnswer,
                    label = { Text("Resposta") },
                    keyboardOptions =
                        KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                        ),
                    isError = state.errors.second != null,
                    supportingText = { state.errors.second?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth().testTag("answer"),
                )
            }
            item {
                Action("Salvar cartão", "save-card", onClick = onSave)
            }
        }
    }
}
