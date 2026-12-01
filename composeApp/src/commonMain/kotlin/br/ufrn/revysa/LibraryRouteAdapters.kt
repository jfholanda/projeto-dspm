package br.ufrn.revysa

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.presentation.LibraryScreenState
import br.ufrn.revysa.presentation.LibraryViewModel
import br.ufrn.revysa.presentation.StudyViewModel
import br.ufrn.revysa.presentation.UiState
import br.ufrn.revysa.presentation.collectAsPlatformState
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeRoute(navigate: (Any) -> Unit) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { snapshot ->
        val materials = viewModel.materials().filter { it.id in snapshot.savedMaterialIds }
        HomeScreen(
            HomeUiState(materialItems(snapshot, materials, viewModel), snapshot.reviewed, viewModel.homeSummary(snapshot)),
            onReview = { navigate(Review) },
            onLibrary = { navigate(LibraryGraph) },
            onSubjects = { navigate(Subjects) },
            onExplore = { navigate(Subjects) },
            onContinueReading = { target -> navigate(Reader(target.materialId, target.chapterIndex)) },
            onMaterial = { navigate(Material(it)) },
        )
    }
}

@Composable
internal fun LibraryRoute(navigate: (Any) -> Unit) {
    val viewModel = koinViewModel<LibraryViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    LibraryStateContent(state, viewModel::retry) { libraryState ->
        LibraryScreen(
            libraryState,
            onQuery = viewModel::onQueryChanged,
            onExplore = viewModel::onExploreChanged,
            onRefresh = viewModel::retry,
            onSubjects = { navigate(Subjects) },
            onMaterial = { navigate(Material(it)) },
        )
    }
}

@Composable
internal fun MaterialRoute(
    id: String,
    navigate: (Any) -> Unit,
) {
    val viewModel = koinViewModel<StudyViewModel>()
    val state by viewModel.state.collectAsPlatformState()
    StudyStateContent(state, viewModel::retry) { snapshot ->
        val material = viewModel.material(id)
        MaterialScreen(
            MaterialUiState(material, material?.let { viewModel.progress(snapshot, it) } ?: 0f, id in snapshot.savedMaterialIds),
            onLibrary = { navigate(LibraryGraph) },
            onAdd = { viewModel.addMaterial(id) },
            onChapter = { navigate(Reader(id, it)) },
            onCreateCard = { navigate(CreateCard(id, 0)) },
            onQuiz = { navigate(Quiz(id)) },
        )
    }
}

internal fun materialItems(
    snapshot: StudySnapshot,
    materials: List<StudyMaterial>,
    viewModel: StudyViewModel,
): List<MaterialItem> = materials.map { MaterialItem(it, viewModel.progress(snapshot, it)) }

@Composable
internal fun StudyStateContent(
    state: UiState<StudySnapshot>,
    onRetry: () -> Unit,
    content: @Composable (StudySnapshot) -> Unit,
) {
    when (state) {
        UiState.Loading -> Screen("Carregando") { item { CircularProgressIndicator() } }
        is UiState.Error ->
            Screen("Não foi possível carregar") {
                item { Text(state.message) }
                item { Action("Tentar novamente", "retry-load", onClick = onRetry) }
            }
        is UiState.Empty -> content(state.value)
        is UiState.Success ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                content(state.value)
                if (state.isStale) StaleContentNotice()
            }
    }
}

@Composable
internal fun LibraryStateContent(
    state: UiState<LibraryScreenState>,
    onRetry: () -> Unit,
    content: @Composable (LibraryScreenState) -> Unit,
) {
    when (state) {
        UiState.Loading -> Screen("Carregando") { item { CircularProgressIndicator() } }
        is UiState.Error ->
            Screen("Não foi possível carregar") {
                item { Text(state.message) }
                item { Action("Tentar novamente", "retry-load", onClick = onRetry) }
            }
        is UiState.Empty -> content(state.value)
        is UiState.Success ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                content(state.value)
                if (state.value.isStale) StaleContentNotice()
            }
    }
}

@Composable
private fun StaleContentNotice() {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Text("Exibindo conteúdo salvo. Atualização pendente.")
    }
}
