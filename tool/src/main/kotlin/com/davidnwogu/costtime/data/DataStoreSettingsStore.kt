package com.davidnwogu.costtime.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.core.PayType
import kotlinx.coroutines.flow.first

class DataStoreSettingsStore(private val dataStore: DataStore<Preferences>) : SettingsStore {
    override suspend fun load(): PaySettings? {
        val p = dataStore.data.first()
        val payType = p[PAY_TYPE]?.let { name -> PayType.entries.firstOrNull { it.name == name } }
            ?: return null
        val amount = p[AMOUNT]?.toBigDecimalOrNull() ?: return null
        val hours = p[HOURS_PER_DAY]?.toBigDecimalOrNull() ?: return null
        val days = p[DAYS_PER_WEEK] ?: return null
        return PaySettings(payType, amount, hours, days)
    }

    override suspend fun save(settings: PaySettings) {
        dataStore.edit {
            it[PAY_TYPE] = settings.payType.name
            it[AMOUNT] = settings.amount.toPlainString()
            it[HOURS_PER_DAY] = settings.hoursPerDay.toPlainString()
            it[DAYS_PER_WEEK] = settings.daysPerWeek
        }
    }

    private companion object {
        val PAY_TYPE = stringPreferencesKey("pay_type")
        val AMOUNT = stringPreferencesKey("amount")
        val HOURS_PER_DAY = stringPreferencesKey("hours_per_day")
        val DAYS_PER_WEEK = intPreferencesKey("days_per_week")
    }
}
