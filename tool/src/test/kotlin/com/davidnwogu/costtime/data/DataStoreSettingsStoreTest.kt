package com.davidnwogu.costtime.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.core.PayType
import java.math.BigDecimal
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
        val hourly = PaySettings(PayType.HOURLY, BigDecimal("17.50"), BigDecimal("7.5"))
        store.save(hourly)
        assertEquals(hourly, store.load())
    }
}
