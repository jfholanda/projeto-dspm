package br.ufrn.revysa.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.StudyMaterial
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.usecase.StudyUseCases
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class LibraryMaterialItem(val material: StudyMaterial, val progress: Float)

internal data class LibraryScreenState(
    val query: String,
    val explore: Boolean,
    val materials: List<LibraryMaterialItem>,
    val isStale: Boolean = false,
)

private data class LibraryFilters(val query: String = "", val explore: Boolean = false)

@OptIn(ExperimentalCoroutinesApi::class)
internal class LibraryViewModel(private val useCases: StudyUseCases) : ViewModel() {
    private val filters = MutableStateFlow(LibraryFilters())
    private val retryRequests = MutableStateFlow(0)

    val state =
        retryRequests
            .flatMapLatest {
                combine(useCases.observeStudy(), useCases.observeCatalog(), filters) { snapshot, catalog, currentFilters ->
                    when (catalog) {
                        CatalogState.Loading -> UiState.Loading
                        CatalogState.Empty ->
                            UiState.Empty(
                                LibraryScreenState(
                                    currentFilters.query,
                                    currentFilters.explore,
                                    emptyList(),
                                ),
                            )
                        is CatalogState.Success -> snapshot.toUiState(currentFilters, catalog.isStale)
                        is CatalogState.Error -> UiState.Error(catalog.reason.message())
                    }
                }
                    .onStart { emit(UiState.Loading) }
                    .catch { emit(UiState.Error(it.message ?: "Não foi possível carregar a biblioteca.")) }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading)

    fun onQueryChanged(query: String) {
        filters.update { it.copy(query = query) }
    }

    fun onExploreChanged(explore: Boolean) {
        filters.update { it.copy(explore = explore) }
    }

    fun retry() {
        retryRequests.update { it + 1 }
        viewModelScope.launch { useCases.refreshCatalog() }
    }

    private fun StudySnapshot.toUiState(
        currentFilters: LibraryFilters,
        isStale: Boolean,
    ): UiState<LibraryScreenState> {
        val materials =
            useCases.libraryMaterials(this, currentFilters.query, currentFilters.explore)
                .map { material -> LibraryMaterialItem(material, useCases.progress(this, material)) }
        val screenState = LibraryScreenState(currentFilters.query, currentFilters.explore, materials, isStale)
        return if (materials.isEmpty()) UiState.Empty(screenState) else UiState.Success(screenState)
    }
}

private fun br.ufrn.revysa.domain.model.CatalogError.message(): String =
    when (this) {
        br.ufrn.revysa.domain.model.CatalogError.NO_CONNECTION -> "Sem conexão e sem catálogo salvo. Conecte-se e tente novamente."
        br.ufrn.revysa.domain.model.CatalogError.INVALID_RESPONSE -> "A resposta do catálogo é inválida. Tente novamente mais tarde."
    }
