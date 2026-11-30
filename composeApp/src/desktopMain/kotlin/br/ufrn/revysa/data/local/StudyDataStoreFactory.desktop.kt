package br.ufrn.revysa.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath
import java.io.File

internal actual fun createStudyDataStore(): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        scope = kotlinx.coroutines.CoroutineScope(SupervisorJob() + Dispatchers.IO),
        produceFile = {
            val directory = File(System.getProperty("user.home"), ".local/share/revysa").apply { mkdirs() }
            File(directory, "revysa.preferences_pb").absolutePath.toPath()
        },
    )
