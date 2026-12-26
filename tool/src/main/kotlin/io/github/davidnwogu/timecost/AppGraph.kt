package io.github.davidnwogu.timecost

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import io.github.davidnwogu.timecost.data.DataStoreSettingsStore
import io.github.davidnwogu.timecost.data.SettingsStore

/** Process-wide singletons. */
object AppGraph {
    @Volatile private var store: SettingsStore? = null

    fun settingsStore(dataStore: DataStore<Preferences>): SettingsStore =
        store ?: synchronized(this) {
            store ?: DataStoreSettingsStore(dataStore).also { store = it }
        }
}
