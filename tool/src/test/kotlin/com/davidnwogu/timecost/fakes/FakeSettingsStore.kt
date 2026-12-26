package com.davidnwogu.timecost.fakes

import com.davidnwogu.timecost.core.PaySettings
import com.davidnwogu.timecost.data.SettingsStore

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
