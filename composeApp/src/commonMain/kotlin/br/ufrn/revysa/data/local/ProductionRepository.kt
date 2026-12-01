package br.ufrn.revysa.data.local

import br.ufrn.revysa.data.remote.GeneratedSupabaseConfig
import br.ufrn.revysa.data.remote.OfficialChapterContentRemoteDataSource
import br.ufrn.revysa.data.remote.SupabaseStudyMaterialRemoteDataSource
import br.ufrn.revysa.data.remote.createPlatformHttpClient
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.repository.StudyRepository
import br.ufrn.revysa.platformEpochMillis

internal fun createProductionStudyRepository(): StudyRepository {
    val httpClient = createPlatformHttpClient()
    val remote =
        SupabaseStudyMaterialRemoteDataSource(
            client = httpClient,
            projectUrl = GeneratedSupabaseConfig.PROJECT_URL,
            publicKey = GeneratedSupabaseConfig.PUBLIC_KEY,
        )
    return DataStoreStudyRepository(
        dataStore = createStudyDataStore(),
        remote = remote,
        initialSnapshot = StudySnapshot.initial(),
        nowMillis = { platformEpochMillis() },
        chapterContentRemote = OfficialChapterContentRemoteDataSource(httpClient),
    )
}
