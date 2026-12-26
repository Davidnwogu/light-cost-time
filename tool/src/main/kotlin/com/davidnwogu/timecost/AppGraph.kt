package com.davidnwogu.timecost

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.davidnwogu.timecost.data.DataStoreSettingsStore
import com.davidnwogu.timecost.data.SettingsStore

/** Process-wide singletons. */
object AppGraph {
    @Volatile private var store: SettingsStore? = null

    fun settingsStore(dataStore: DataStore<Preferences>): SettingsStore =
        store ?: synchronized(this) {
            store ?: DataStoreSettingsStore(dataStore).also { store = it }
        }
}
