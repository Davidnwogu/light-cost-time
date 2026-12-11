package com.davidnwogu.costtime.settings

import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.core.PayType
import com.davidnwogu.costtime.core.SettingsDraft
import com.davidnwogu.costtime.data.SettingsStore
import com.davidnwogu.costtime.fakes.FakeSettingsStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

private val monthly = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 5)

class SettingsModelTest {
    @Test fun loadsExisting() = runTest {
        val m = SettingsModel(FakeSettingsStore(monthly)); m.load()
        assertEquals(SettingsDraft.from(monthly), m.draft.value)
    }

    @Test fun defaultsOnFirstRun() = runTest {
        val m = SettingsModel(FakeSettingsStore(null)); m.load()
        assertEquals(SettingsDraft(), m.draft.value); assertFalse(m.canSave.value)
    }

    @Test fun saveWritesStore() = runTest {
        val store = FakeSettingsStore(null); val m = SettingsModel(store); m.load()
        m.setPayType(PayType.HOURLY); m.setAmount("17.50"); m.setHoursPerDay("12")
        assertTrue(m.canSave.value); assertTrue(m.save())
        assertEquals(PaySettings(PayType.HOURLY, BigDecimal("17.50"), BigDecimal("12")), store.settings)
    }

    @Test fun invalidDoesNotSave() = runTest {
        val store = FakeSettingsStore(null); val m = SettingsModel(store); m.load()
        m.setAmount("0"); assertFalse(m.save()); assertNull(store.settings)
    }

    @Test fun amountInvalidFlag() = runTest {
        val m = SettingsModel(FakeSettingsStore(null)); m.load()
        assertFalse(m.amountInvalid.value)
        m.setAmount("2,200"); assertTrue(m.amountInvalid.value); assertFalse(m.canSave.value)
        m.setAmount("2200"); assertFalse(m.amountInvalid.value)
        m.setAmount(""); assertFalse(m.amountInvalid.value)
    }

    @Test fun storeFailureIsReportedAndClearedByEdit() = runTest {
        val failing = object : SettingsStore {
            override suspend fun load(): PaySettings? = null
            override suspend fun save(settings: PaySettings) = throw java.io.IOException("disk full")
        }
        val m = SettingsModel(failing); m.load(); m.setAmount("2200")
        assertFalse(m.save()); assertTrue(m.saveFailed.value); assertFalse(m.saving.value)
        m.setAmount("2300"); assertFalse(m.saveFailed.value)
    }

    @Test fun invalidDraftIsNotReportedAsStoreFailure() = runTest {
        val m = SettingsModel(FakeSettingsStore(null)); m.load()
        assertFalse(m.save()); assertFalse(m.saveFailed.value)
    }
}
