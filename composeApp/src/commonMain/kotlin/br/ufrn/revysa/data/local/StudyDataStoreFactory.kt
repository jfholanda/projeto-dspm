package br.ufrn.revysa.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

internal expect fun createStudyDataStore(): DataStore<Preferences>
