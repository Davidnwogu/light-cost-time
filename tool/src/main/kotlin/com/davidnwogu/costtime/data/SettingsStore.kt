package com.davidnwogu.costtime.data

import com.davidnwogu.costtime.core.PaySettings

interface SettingsStore {
    suspend fun load(): PaySettings?
    suspend fun save(settings: PaySettings)
}
