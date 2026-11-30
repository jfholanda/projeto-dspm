package br.ufrn.revysa.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath

internal actual fun createStudyDataStore(): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        scope = kotlinx.coroutines.CoroutineScope(SupervisorJob() + Dispatchers.IO),
        produceFile = {
            val directory = AndroidStoreContext.applicationContext.filesDir.resolve("datastore").apply { mkdirs() }
            directory.resolve("revysa.preferences_pb").absolutePath.toPath()
        },
    )
