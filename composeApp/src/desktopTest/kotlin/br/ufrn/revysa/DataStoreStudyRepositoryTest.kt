package br.ufrn.revysa

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import br.ufrn.revysa.data.demo.demoCatalog
import br.ufrn.revysa.data.local.DataStoreStudyRepository
import br.ufrn.revysa.data.remote.NoConnectionException
import br.ufrn.revysa.data.remote.StudyMaterialRemoteDataSource
import br.ufrn.revysa.domain.model.CatalogError
import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.domain.model.StudyMaterial
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

internal class DataStoreStudyRepositoryTest {
    @Test
    fun reopensWithPersistedStudySnapshotAndStaleCatalogWithoutNetwork() =
        runTest {
            val file = Files.createTempDirectory("revysa-cache").resolve("study.preferences_pb").toFile()
            val dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            val store = newStore(file, dataStoreScope)
            val firstRepository =
                DataStoreStudyRepository(store, FixedRemote(), nowMillis = { FIRST_UPDATE_TIME }, scope = repositoryScope)

            assertIs<CatalogState.Success>(firstRepository.observeCatalog().first { it is CatalogState.Success })
            val reference = ChapterReference("machine-learning", 0)
            firstRepository.markChapterRead(reference)
            assertTrue(reference in firstRepository.currentStudy().readChapters)
            assertEquals(FIRST_UPDATE_TIME, store.data.first()[longPreferencesKey("study_catalog_updated_at")])

            repositoryScope.cancel()
            dataStoreScope.cancel()

            val reopenedStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val reopenedRepositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            val reopenedRepository =
                DataStoreStudyRepository(
                    newStore(file, reopenedStoreScope),
                    FixedRemote(failOffline = true),
                    nowMillis = { 84L },
                    scope = reopenedRepositoryScope,
                )

            val restoredCatalog =
                assertIs<CatalogState.Success>(
                    reopenedRepository.observeCatalog().first { it is CatalogState.Success },
                )
            assertTrue(restoredCatalog.isStale)
            assertEquals(DEMO_MATERIAL_COUNT, restoredCatalog.materials.size)
            val restoredSnapshot = reopenedRepository.observeStudy().first { reference in it.readChapters }
            assertEquals(listOf(reference), restoredSnapshot.readChapters)

            reopenedRepositoryScope.cancel()
            reopenedStoreScope.cancel()
            file.delete()
            file.parentFile?.deleteRecursively()
        }

    @Test
    fun showsRecoverableOfflineErrorWhenThereIsNoCachedCatalog() =
        runTest {
            val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
            val file = Files.createTempDirectory("revysa-empty").resolve("study.preferences_pb").toFile()
            val repository =
                DataStoreStudyRepository(
                    newStore(file, storeScope),
                    FixedRemote(failOffline = true),
                    nowMillis = { 0L },
                    scope = repositoryScope,
                )

            val error = assertIs<CatalogState.Error>(repository.observeCatalog().first { it is CatalogState.Error })

            assertEquals(CatalogError.NO_CONNECTION, error.reason)
            repositoryScope.cancel()
            storeScope.cancel()
            file.parentFile?.deleteRecursively()
        }

    @Test
    fun keepsFreshCatalogAndStudyChangesVisibleWhenDataStoreWritesFail() =
        runTest {
            val repository = DataStoreStudyRepository(FailingWriteStore(), FixedRemote(), nowMillis = { 0L })

            assertIs<CatalogState.Success>(repository.observeCatalog().first { it is CatalogState.Success })
            repository.addMaterial("redes")

            assertTrue("redes" in repository.currentStudy().savedMaterialIds)
            assertEquals(DEMO_MATERIAL_COUNT, repository.allMaterials().size)
        }

    private fun newStore(
        file: java.io.File,
        scope: CoroutineScope,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { file.absolutePath.toPath() })

    private class FixedRemote(private val failOffline: Boolean = false) : StudyMaterialRemoteDataSource {
        override suspend fun fetchPublishedMaterials(): List<StudyMaterial> =
            if (failOffline) throw NoConnectionException() else demoCatalog
    }

    private class FailingWriteStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flowOf(emptyPreferences())

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences = error("disco indisponível")
    }

    private companion object {
        const val DEMO_MATERIAL_COUNT = 5
        const val FIRST_UPDATE_TIME = 42L
    }
}
