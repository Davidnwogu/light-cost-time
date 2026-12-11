package com.davidnwogu.costtime

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.davidnwogu.costtime.data.DataStoreSettingsStore
import com.davidnwogu.costtime.data.SettingsStore

/** Process-wide singletons. */
object AppGraph {
    @Volatile private var store: SettingsStore? = null

    fun settingsStore(dataStore: DataStore<Preferences>): SettingsStore =
        store ?: synchronized(this) {
            store ?: DataStoreSettingsStore(dataStore).also { store = it }
        }
}
