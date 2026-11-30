package br.ufrn.revysa

import br.ufrn.revysa.domain.repository.StudyRepository
import br.ufrn.revysa.domain.usecase.EpochClock
import br.ufrn.revysa.domain.usecase.StudyUseCases
import br.ufrn.revysa.presentation.AuthViewModel
import br.ufrn.revysa.presentation.LibraryViewModel
import br.ufrn.revysa.presentation.StudyViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

internal fun appModule(repository: StudyRepository): Module =
    module {
        single<StudyRepository> { repository }
        single { EpochClock { platformEpochMillis() } }
        single { StudyUseCases(get(), get()) }
        viewModel { LibraryViewModel(get()) }
        viewModel { StudyViewModel(get()) }
        viewModel { AuthViewModel() }
    }
