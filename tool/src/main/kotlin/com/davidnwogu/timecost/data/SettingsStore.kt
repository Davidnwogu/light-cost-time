package com.davidnwogu.timecost.data

import com.davidnwogu.timecost.core.PaySettings

interface SettingsStore {
    suspend fun load(): PaySettings?
    suspend fun save(settings: PaySettings)
}
