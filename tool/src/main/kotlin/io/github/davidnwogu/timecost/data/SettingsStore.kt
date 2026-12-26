package io.github.davidnwogu.timecost.data

import io.github.davidnwogu.timecost.core.PaySettings

interface SettingsStore {
    suspend fun load(): PaySettings?
    suspend fun save(settings: PaySettings)
}
