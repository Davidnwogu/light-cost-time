package io.github.davidnwogu.timecost.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.core.PayType
import java.math.BigDecimal
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

class DataStoreSettingsStoreTest {
    private fun TestScope.newStore() = DataStoreSettingsStore(
        PreferenceDataStoreFactory.create(scope = backgroundScope) {
            createTempDirectory().resolve("settings.preferences_pb").toFile()
        })

    @Test fun loadIsNullWhenEmpty() = runTest { assertNull(newStore().load()) }

    @Test fun saveThenLoad() = runTest {
        val store = newStore()
        val monthly = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 4)
        store.save(monthly)
        assertEquals(monthly, store.load())
        val paycheck = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("7.5"), paycheckHours = BigDecimal("79.5"))
        store.save(paycheck)
        assertEquals(paycheck, store.load())
        // Switching back must not leave paycheck hours on monthly settings.
        store.save(monthly)
        assertEquals(monthly, store.load())
    }

    @Test fun paycheckWithoutHoursPerDay() = runTest {
        val store = newStore()
        store.save(PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 5))
        val paycheck = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), paycheckHours = BigDecimal("80"))
        store.save(paycheck)
        assertEquals(paycheck, store.load())
    }

    @Test fun oldHourlySettingsLoadAsUnset() = runTest {
        // Before 0.2.0 "HOURLY" stored a net hourly rate; it has no paycheck hours to convert.
        val ds = rawStore(createTempDirectory().resolve("settings.preferences_pb").toFile())
        ds.edit {
            it[stringPreferencesKey("pay_type")] = "HOURLY"
            it[stringPreferencesKey("amount")] = "17.50"
            it[stringPreferencesKey("hours_per_day")] = "8"
            it[intPreferencesKey("days_per_week")] = 5
        }
        assertNull(DataStoreSettingsStore(ds).load())
    }

    private fun TestScope.rawStore(file: java.io.File): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = backgroundScope) { file }

    @Test fun corruptFileLoadsNull() = runTest {
        val file = createTempDirectory().resolve("settings.preferences_pb").toFile()
        file.writeBytes(byteArrayOf(1, 2, 3, 99, 120, 0, 55, 66, 77, 88, 99, 111))
        assertNull(DataStoreSettingsStore(rawStore(file)).load())
    }

    @Test fun outOfRangeStoredValueLoadsNull() = runTest {
        val ds = rawStore(createTempDirectory().resolve("settings.preferences_pb").toFile())
        ds.edit {
            it[stringPreferencesKey("pay_type")] = "MONTHLY"
            it[stringPreferencesKey("amount")] = "2200"
            it[stringPreferencesKey("hours_per_day")] = "0"
            it[intPreferencesKey("days_per_week")] = 5
        }
        assertNull(DataStoreSettingsStore(ds).load())
    }

    @Test fun wrongTypedKeyLoadsNull() = runTest {
        val ds = rawStore(createTempDirectory().resolve("settings.preferences_pb").toFile())
        ds.edit {
            it[intPreferencesKey("pay_type")] = 7
            it[stringPreferencesKey("amount")] = "2200"
        }
        assertNull(DataStoreSettingsStore(ds).load())
    }
}
