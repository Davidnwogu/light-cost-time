package com.davidnwogu.costtime.settings

import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.core.PayType
import com.davidnwogu.costtime.core.SettingsDraft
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
        m.setPayType(PayType.PAYCHECK); m.setAmount("1240"); m.setHoursPerDay("12")
        assertFalse(m.canSave.value) // no paycheck hours yet
        m.setPaycheckHours("80")
        assertTrue(m.canSave.value); assertTrue(m.save())
        assertEquals(
            PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("12"), paycheckHours = BigDecimal("80")),
            store.settings,
        )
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
        val failing = FakeSettingsStore(saveError = java.io.IOException("disk full"))
        val m = SettingsModel(failing); m.load(); m.setAmount("2200")
        assertFalse(m.save()); assertEquals(SaveState.FAILED, m.saveState.value)
        m.setAmount("2300"); assertEquals(SaveState.IDLE, m.saveState.value)
    }

    @Test fun invalidDraftIsNotReportedAsStoreFailure() = runTest {
        val m = SettingsModel(FakeSettingsStore(null)); m.load()
        assertFalse(m.save()); assertEquals(SaveState.IDLE, m.saveState.value)
    }
}
