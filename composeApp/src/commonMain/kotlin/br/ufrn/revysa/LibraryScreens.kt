package br.ufrn.revysa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.ufrn.revysa.domain.model.HomePrimaryAction
import br.ufrn.revysa.domain.model.StudyReadingSuggestion
import br.ufrn.revysa.presentation.LibraryScreenState

@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onReview: () -> Unit,
    onLibrary: () -> Unit,
    onSubjects: () -> Unit,
    onExplore: () -> Unit,
    onContinueReading: (StudyReadingSuggestion) -> Unit,
    onMaterial: (String) -> Unit,
) {
    Screen("Seu próximo passo de estudo") {
        item { Text("Leia, registre ideias e revise o que aprendeu.") }
        when (state.summary.primaryAction) {
            HomePrimaryAction.REVIEW ->
                item {
                    val count = state.summary.dueReviewCount
                    val label = if (count == 1) "Revisar 1 cartão" else "Revisar $count cartões"
                    Action(label, "start-review", onClick = onReview)
                }
            HomePrimaryAction.CONTINUE_READING ->
                state.summary.nextReading?.let { suggestion ->
                    item {
                        Action(
                            "Continuar: ${suggestion.chapterTitle}",
                            "continue-reading",
                            onClick = { onContinueReading(suggestion) },
                        )
                    }
                }
            HomePrimaryAction.EXPLORE_CATALOG -> item { Action("Explorar catálogo", "explore-catalog", onClick = onExplore) }
        }
        if (state.summary.primaryAction == HomePrimaryAction.REVIEW) {
            state.summary.nextReading?.let { suggestion ->
                item { Text("Continue sua leitura", style = MaterialTheme.typography.titleLarge) }
                item {
                    Action(
                        "${suggestion.materialTitle}: ${suggestion.chapterTitle}",
                        "continue-reading",
                        onClick = { onContinueReading(suggestion) },
                    )
                }
            }
        }
        item { Action("Abrir biblioteca", "open-library", onClick = onLibrary) }
        item { Action("Ver disciplinas", "open-subjects", onClick = onSubjects) }
        item { Text("Continue estudando", style = MaterialTheme.typography.titleLarge) }
        if (state.materials.isEmpty()) item { EmptyMessage("Sua biblioteca está vazia. Explore o catálogo para começar.") }
        items(state.materials, key = { it.material.id }) { item ->
            MaterialCard(item.material, item.progress) { onMaterial(item.material.id) }
        }
        item { Text("${state.reviewed} revisões realizadas nesta sessão.") }
    }
}

@Composable
internal fun LibraryScreen(
    state: LibraryScreenState,
    onQuery: (String) -> Unit,
    onExplore: (Boolean) -> Unit,
    onSubjects: () -> Unit,
    onMaterial: (String) -> Unit,
    onRefresh: () -> Unit = {},
) {
    Screen("Sua biblioteca") {
        item {
            FilterChip(
                selected = !state.explore,
                onClick = { onExplore(false) },
                label = { Text("Meus materiais") },
                modifier = Modifier.heightIn(min = 48.dp).testTag("my-materials"),
            )
            FilterChip(
                selected = state.explore,
                onClick = { onExplore(true) },
                label = { Text("Explorar catálogo") },
                modifier = Modifier.heightIn(min = 48.dp).testTag("explore"),
            )
        }
        item { Action("Atualizar catálogo", "refresh-catalog", onClick = onRefresh) }
        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQuery,
                label = { Text("Buscar material ou disciplina") },
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search,
                    ),
                keyboardActions =
                    KeyboardActions(onSearch = {
                        defaultKeyboardAction(ImeAction.Done)
                    }),
                modifier = Modifier.fillMaxWidth().testTag("search"),
                singleLine = true,
            )
        }
        item { Action("Ver disciplinas", "subjects", onClick = onSubjects) }
        if (state.materials.isEmpty()) item { EmptyMessage("Nenhum material encontrado. Tente outra busca ou explore o catálogo.") }
        items(state.materials, key = { it.material.id }) { item ->
            MaterialCard(item.material, item.progress) { onMaterial(item.material.id) }
        }
    }
}

@Composable
internal fun SubjectsScreen(
    materials: List<StudyMaterial>,
    onMaterial: (String) -> Unit,
) {
    Screen("Disciplinas") {
        if (materials.isEmpty()) item { EmptyMessage("Nenhuma disciplina disponível.") }
        items(materials, key = { it.id }) { material ->
            Card(onClick = { onMaterial(material.id) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(material.subject, style = MaterialTheme.typography.titleLarge)
                    Text(material.title)
                }
            }
        }
    }
}

@Composable
internal fun MaterialScreen(
    state: MaterialUiState,
    onLibrary: () -> Unit,
    onAdd: () -> Unit,
    onChapter: (Int) -> Unit,
    onCreateCard: () -> Unit,
    onQuiz: () -> Unit,
) {
    val material = state.material
    if (material == null) {
        Screen("Material indisponível") {
            item { EmptyMessage("Este material não foi encontrado no catálogo.") }
            item { Action("Abrir biblioteca", "open-library", onClick = onLibrary) }
        }
        return
    }
    Screen(material.title) {
        item { Text(material.subject, color = MaterialTheme.colorScheme.primary) }
        item { Text(material.description) }
        item { ReadingProgress(state.progress) }
        if (!state.saved) item { Action("Adicionar à biblioteca", "add-material", onClick = onAdd) }
        item { Text("Capítulos", style = MaterialTheme.typography.titleLarge) }
        items(material.chapters.indices.toList(), key = { it }) { index ->
            Action("${index + 1}. ${material.chapters[index].title}", "chapter-$index") { onChapter(index) }
        }
        item { Action("Criar flashcard", "create-card", onClick = onCreateCard) }
        item { Action("Fazer quiz", "open-quiz", onClick = onQuiz) }
    }
}
