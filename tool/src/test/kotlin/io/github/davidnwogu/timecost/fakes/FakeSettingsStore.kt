package io.github.davidnwogu.timecost.fakes

import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.data.SettingsStore

class FakeSettingsStore(
    var settings: PaySettings? = null,
    var saveError: Exception? = null,
) : SettingsStore {
    override suspend fun load(): PaySettings? = settings
    override suspend fun save(settings: PaySettings) {
        saveError?.let { throw it }
        this.settings = settings
    }
}
