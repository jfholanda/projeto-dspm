package br.ufrn.revysa

import app.cash.turbine.test
import br.ufrn.revysa.data.demo.InMemoryStudyRepository
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.repository.StudyRepository
import br.ufrn.revysa.domain.usecase.EpochClock
import br.ufrn.revysa.domain.usecase.StudyUseCases
import br.ufrn.revysa.presentation.LibraryScreenState
import br.ufrn.revysa.presentation.LibraryViewModel
import br.ufrn.revysa.presentation.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
internal class LibraryViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setMainDispatcher() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun resetMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun emitsLoadingThenSuccessForSavedMaterials() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.state.test {
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                val state = assertIs<UiState.Success<LibraryScreenState>>(awaitItem()).value
                assertEquals(listOf("machine-learning", "design-software"), state.materials.map { it.material.id })
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun emitsEmptyWhenPersonalLibraryHasNoMaterials() =
        runTest(dispatcher) {
            val viewModel = viewModel(StudySnapshot(savedMaterialIds = emptyList(), cards = emptyList()))
            viewModel.state.test {
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                val state = assertIs<UiState.Empty<LibraryScreenState>>(awaitItem()).value
                assertEquals(emptyList(), state.materials)
                assertEquals(false, state.explore)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun emitsErrorAndRetriesAfterRepositoryRecovers() =
        runTest(dispatcher) {
            val repository = RecoverableRepository()
            val viewModel = viewModel(repository = repository)
            viewModel.state.test {
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                assertEquals("Falha de demonstração", assertIs<UiState.Error>(awaitItem()).message)

                repository.recover()
                viewModel.retry()
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                assertIs<UiState.Success<LibraryScreenState>>(awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun searchFiltersByTitleAndEmitsEmptyForNoMatches() =
        runTest(dispatcher) {
            val viewModel = viewModel()
            viewModel.state.test {
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                assertIs<UiState.Success<LibraryScreenState>>(awaitItem())

                viewModel.onQueryChanged("máquina")
                runCurrent()
                val result = assertIs<UiState.Success<LibraryScreenState>>(awaitItem()).value
                assertEquals("máquina", result.query)
                assertEquals(listOf("machine-learning"), result.materials.map { it.material.id })

                viewModel.onQueryChanged("sem resultados")
                runCurrent()
                val empty = assertIs<UiState.Empty<LibraryScreenState>>(awaitItem()).value
                assertEquals("sem resultados", empty.query)
                assertEquals(emptyList(), empty.materials)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun exploreShowsCatalogAndPersonalModeTracksSavedMaterials() =
        runTest(dispatcher) {
            val repository = InMemoryStudyRepository(StudySnapshot.initial().copy(savedMaterialIds = listOf("machine-learning")))
            val viewModel = viewModel(repository = repository)
            viewModel.state.test {
                assertIs<UiState.Loading>(awaitItem())
                runCurrent()
                val personal = assertIs<UiState.Success<LibraryScreenState>>(awaitItem()).value
                assertEquals(listOf("machine-learning"), personal.materials.map { it.material.id })

                viewModel.onQueryChanged("redes")
                runCurrent()
                assertIs<UiState.Empty<LibraryScreenState>>(awaitItem())
                viewModel.onExploreChanged(true)
                runCurrent()
                val explored = assertIs<UiState.Success<LibraryScreenState>>(awaitItem()).value
                assertEquals(true, explored.explore)
                assertEquals(listOf("redes"), explored.materials.map { it.material.id })

                viewModel.onExploreChanged(false)
                runCurrent()
                assertIs<UiState.Empty<LibraryScreenState>>(awaitItem())
                repository.addMaterial("redes")
                runCurrent()
                val updated = assertIs<UiState.Success<LibraryScreenState>>(awaitItem()).value
                assertEquals(listOf("redes"), updated.materials.map { it.material.id })
                cancelAndIgnoreRemainingEvents()
            }
        }

    private fun viewModel(
        snapshot: StudySnapshot = StudySnapshot.initial(),
        repository: StudyRepository = InMemoryStudyRepository(snapshot),
    ) = LibraryViewModel(StudyUseCases(repository, EpochClock { 0L }))

    private class RecoverableRepository(
        private val delegate: InMemoryStudyRepository = InMemoryStudyRepository(),
    ) : StudyRepository by delegate {
        private val shouldFail = MutableStateFlow(true)

        override fun observeStudy() =
            shouldFail.flatMapLatest { fail ->
                if (fail) flow { error("Falha de demonstração") } else delegate.observeStudy()
            }

        fun recover() {
            shouldFail.value = false
        }
    }
}
