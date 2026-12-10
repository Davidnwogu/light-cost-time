package com.davidnwogu.costtime.fakes

import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.data.SettingsStore

class FakeSettingsStore(var settings: PaySettings? = null) : SettingsStore {
    override suspend fun load(): PaySettings? = settings
    override suspend fun save(settings: PaySettings) {
        this.settings = settings
    }
}
