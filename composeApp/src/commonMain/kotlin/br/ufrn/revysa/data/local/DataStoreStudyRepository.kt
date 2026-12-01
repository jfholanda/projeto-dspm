package br.ufrn.revysa.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import br.ufrn.revysa.data.remote.ChapterContentRemoteDataSource
import br.ufrn.revysa.data.remote.InvalidCatalogResponseException
import br.ufrn.revysa.data.remote.NoConnectionException
import br.ufrn.revysa.data.remote.StudyMaterialRemoteDataSource
import br.ufrn.revysa.domain.model.CatalogError
import br.ufrn.revysa.domain.model.CatalogState
import br.ufrn.revysa.domain.model.Chapter
import br.ufrn.revysa.domain.model.ChapterReference
import br.ufrn.revysa.domain.model.StudyCard
import br.ufrn.revysa.domain.model.StudyMaterial
import br.ufrn.revysa.domain.model.StudyNote
import br.ufrn.revysa.domain.model.StudySnapshot
import br.ufrn.revysa.domain.repository.StudyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Suppress("TooManyFunctions", "SwallowedException")
internal class DataStoreStudyRepository(
    private val dataStore: DataStore<Preferences>,
    private val remote: StudyMaterialRemoteDataSource,
    initialSnapshot: StudySnapshot = StudySnapshot.initial(),
    private val nowMillis: () -> Long,
    private val chapterContentRemote: ChapterContentRemoteDataSource =
        ChapterContentRemoteDataSource {
            error("Fonte de capítulos não configurada.")
        },
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) : StudyRepository {
    private val codec = StudyStorageCodec()
    private val mutableSnapshot = MutableStateFlow(initialSnapshot)
    private val mutableMaterials = MutableStateFlow<List<StudyMaterial>>(emptyList())
    private val mutableCatalog = MutableStateFlow<CatalogState>(CatalogState.Loading)
    private val ready = CompletableDeferred<Unit>()
    private val refreshMutex = Mutex()
    private val mutationMutex = Mutex()
    private val chapterLoadMutex = Mutex()
    private var hasCachedCatalog = false

    init {
        scope.launch {
            try {
                val preferences = dataStore.data.first()
                preferences[SNAPSHOT_KEY]?.let { mutableSnapshot.value = codec.decodeSnapshot(it) }
                preferences[CATALOG_KEY]?.let { encoded ->
                    val cached = codec.decodeCatalog(encoded)
                    hasCachedCatalog = true
                    mutableMaterials.value = cached
                    mutableCatalog.value = if (cached.isEmpty()) CatalogState.Empty else CatalogState.Success(cached, isStale = true)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // A damaged local record is recoverable through a network refresh.
            } finally {
                ready.complete(Unit)
            }
            refreshCatalog()
        }
    }

    override fun observeStudy(): Flow<StudySnapshot> = mutableSnapshot.asStateFlow()

    override fun observeCatalog(): Flow<CatalogState> = mutableCatalog.asStateFlow()

    override suspend fun refreshCatalog() {
        ready.await()
        refreshMutex.withLock {
            if (hasCachedCatalog && mutableMaterials.value.isNotEmpty()) {
                mutableCatalog.value = CatalogState.Success(mutableMaterials.value, isStale = true)
            } else {
                mutableCatalog.value = CatalogState.Loading
            }
            try {
                val latest = remote.fetchPublishedMaterials()
                mutableMaterials.value = latest
                hasCachedCatalog = true
                try {
                    dataStore.edit { preferences ->
                        preferences[CATALOG_KEY] = codec.encodeCatalog(latest)
                        preferences[LAST_UPDATED_KEY] = nowMillis()
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // Keep the fresh server response usable in memory if the cache is temporarily read-only.
                }
                mutableCatalog.value = if (latest.isEmpty()) CatalogState.Empty else CatalogState.Success(latest, isStale = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (offline: NoConnectionException) {
                mutableCatalog.value = stateOnFetchFailure(CatalogError.NO_CONNECTION)
            } catch (_: InvalidCatalogResponseException) {
                mutableCatalog.value = stateOnFetchFailure(CatalogError.INVALID_RESPONSE)
            } catch (_: Exception) {
                mutableCatalog.value = stateOnFetchFailure(CatalogError.INVALID_RESPONSE)
            }
        }
    }

    override fun currentStudy(): StudySnapshot = mutableSnapshot.value

    override fun findMaterial(id: String): StudyMaterial? = mutableMaterials.value.firstOrNull { it.id == id }

    override suspend fun loadChapter(
        materialId: String,
        chapter: Int,
    ): Chapter? =
        chapterLoadMutex.withLock {
            val chapterIndex = chapter
            val chapterData = findMaterial(materialId)?.chapters?.getOrNull(chapterIndex) ?: return@withLock null
            if (!chapterData.loadsFromSource ||
                (chapterData.text.isNotBlank() && chapterData.text != CHAPTER_PLACEHOLDER)
            ) {
                return@withLock chapterData
            }

            val cacheKey = chapterContentKey(materialId, chapterIndex)
            val cachedText = dataStore.data.first()[cacheKey]
            val content = cachedText ?: chapterContentRemote.fetch(chapterData)
            require(content.isNotBlank()) { "A fonte não retornou conteúdo para este capítulo." }
            if (cachedText == null) {
                try {
                    dataStore.edit { it[cacheKey] = content }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    // The chapter remains readable during this session if local storage is unavailable.
                }
            }
            val loadedChapter = chapterData.copy(text = content)
            mutableMaterials.value =
                mutableMaterials.value.map { material ->
                    if (material.id != materialId) {
                        material
                    } else {
                        material.copy(
                            chapters =
                                material.chapters.mapIndexed {
                                        index,
                                        item,
                                    ->
                                    if (index == chapterIndex) loadedChapter else item
                                },
                        )
                    }
                }
            loadedChapter
        }

    override fun allMaterials(): List<StudyMaterial> = mutableMaterials.value

    override suspend fun addMaterial(id: String) {
        if (findMaterial(id) == null || id in currentStudy().savedMaterialIds) return
        updateSnapshot { copy(savedMaterialIds = savedMaterialIds + id) }
    }

    override suspend fun markChapterRead(reference: ChapterReference) {
        if (findMaterial(reference.materialId)?.chapters?.getOrNull(reference.chapter) == null) return
        if (reference in currentStudy().readChapters) return
        updateSnapshot { copy(readChapters = readChapters + reference) }
    }

    override suspend fun toggleHighlight(reference: ChapterReference) {
        if (findMaterial(reference.materialId)?.chapters?.getOrNull(reference.chapter) == null) return
        updateSnapshot { copy(highlights = if (reference in highlights) highlights - reference else highlights + reference) }
    }

    override suspend fun saveNote(note: StudyNote) {
        if (findMaterial(note.materialId)?.chapters?.getOrNull(note.chapter) == null) return
        updateSnapshot { copy(notes = notes + note) }
    }

    override suspend fun createCard(card: StudyCard) {
        if (findMaterial(card.materialId)?.chapters?.getOrNull(card.chapter) == null) return
        if (currentStudy().cards.any { it.id == card.id }) return
        updateSnapshot { copy(cards = cards + card) }
    }

    override suspend fun submitQuiz(
        materialId: String,
        correct: Boolean,
    ) {
        if (findMaterial(materialId) == null) return
        updateSnapshot { copy(quizResults = quizResults + (materialId to correct)) }
    }

    override suspend fun scheduleCardReview(
        cardId: String,
        intervalDays: Double,
        nextReviewAtEpochMillis: Long,
    ) {
        if (currentStudy().cards.none { it.id == cardId }) return
        updateSnapshot {
            copy(
                cards =
                    cards.map { card ->
                        if (card.id == cardId) {
                            card.copy(intervalDays = intervalDays, nextReviewAtEpochMillis = nextReviewAtEpochMillis)
                        } else {
                            card
                        }
                    },
                reviewed = reviewed + 1,
            )
        }
    }

    private fun stateOnFetchFailure(reason: CatalogError): CatalogState =
        if (hasCachedCatalog && mutableMaterials.value.isNotEmpty()) {
            CatalogState.Success(mutableMaterials.value, isStale = true)
        } else {
            CatalogState.Error(reason)
        }

    private suspend fun updateSnapshot(transform: StudySnapshot.() -> StudySnapshot) {
        mutationMutex.withLock {
            val updated = mutableSnapshot.value.transform()
            mutableSnapshot.value = updated
            try {
                dataStore.edit { it[SNAPSHOT_KEY] = codec.encodeSnapshot(updated) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the successful in-memory update visible even if storage is temporarily unavailable.
            }
        }
    }

    private companion object {
        val SNAPSHOT_KEY = stringPreferencesKey("study_snapshot")
        val CATALOG_KEY = stringPreferencesKey("study_catalog")
        val LAST_UPDATED_KEY = longPreferencesKey("study_catalog_updated_at")
        const val CHAPTER_PLACEHOLDER = "Conteúdo carregado da fonte oficial quando o capítulo é aberto."

        fun chapterContentKey(
            materialId: String,
            chapterIndex: Int,
        ) = stringPreferencesKey("chapter_content_v2_${materialId}_$chapterIndex")
    }
}
