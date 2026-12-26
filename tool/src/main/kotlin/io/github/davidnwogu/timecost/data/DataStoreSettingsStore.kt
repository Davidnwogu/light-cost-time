package io.github.davidnwogu.timecost.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.core.PayType
import io.github.davidnwogu.timecost.core.SettingsDraft
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class DataStoreSettingsStore(private val dataStore: DataStore<Preferences>) : SettingsStore {
    override suspend fun load(): PaySettings? = try {
        val p = dataStore.data.first()
        val payType = p[PAY_TYPE]?.let { name -> PayType.entries.firstOrNull { it.name == name } }
        val amount = p[AMOUNT]?.toBigDecimalOrNull()
        val hours = p[HOURS_PER_DAY]?.toBigDecimalOrNull()
        val days = p[DAYS_PER_WEEK]
        val paycheckHours = p[PAYCHECK_HOURS]?.toBigDecimalOrNull()
        if (payType == null || amount == null) {
            null
        } else {
            // Re-validate stored ranges; a hand-edited or corrupt value must not crash callers.
            SettingsDraft.from(PaySettings(payType, amount, hours, days, paycheckHours)).toSettings()
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    override suspend fun save(settings: PaySettings) {
        dataStore.edit {
            it[PAY_TYPE] = settings.payType.name
            it[AMOUNT] = settings.amount.toPlainString()
            val hoursPerDay = settings.hoursPerDay
            if (hoursPerDay == null) it.remove(HOURS_PER_DAY) else it[HOURS_PER_DAY] = hoursPerDay.toPlainString()
            val daysPerWeek = settings.daysPerWeek
            if (daysPerWeek == null) it.remove(DAYS_PER_WEEK) else it[DAYS_PER_WEEK] = daysPerWeek
            val paycheckHours = settings.paycheckHours
            if (paycheckHours == null) it.remove(PAYCHECK_HOURS) else it[PAYCHECK_HOURS] = paycheckHours.toPlainString()
        }
    }

    private companion object {
        val PAY_TYPE = stringPreferencesKey("pay_type")
        val AMOUNT = stringPreferencesKey("amount")
        val HOURS_PER_DAY = stringPreferencesKey("hours_per_day")
        val DAYS_PER_WEEK = intPreferencesKey("days_per_week")
        val PAYCHECK_HOURS = stringPreferencesKey("paycheck_hours")
    }
}
