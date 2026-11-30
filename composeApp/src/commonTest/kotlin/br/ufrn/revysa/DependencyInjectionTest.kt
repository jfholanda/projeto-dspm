package br.ufrn.revysa

import br.ufrn.revysa.data.demo.InMemoryStudyRepository
import br.ufrn.revysa.domain.repository.StudyRepository
import br.ufrn.revysa.domain.usecase.StudyUseCases
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

internal class DependencyInjectionTest {
    @Test
    fun moduleProvidesRepositoryAndUseCasesFromDomainBindings() {
        val repository = InMemoryStudyRepository()
        val application = koinApplication { modules(appModule(repository)) }
        try {
            assertSame(repository, application.koin.get<StudyRepository>())
            assertNotNull(application.koin.get<StudyUseCases>())
        } finally {
            application.close()
        }
    }
}
