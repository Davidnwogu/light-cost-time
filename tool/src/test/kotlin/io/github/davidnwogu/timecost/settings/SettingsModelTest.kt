package io.github.davidnwogu.timecost.settings

import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.core.PayType
import io.github.davidnwogu.timecost.core.SettingsDraft
import io.github.davidnwogu.timecost.fakes.FakeSettingsStore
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
        m.setPayType(PayType.PAYCHECK); m.setAmount("1240")
        assertFalse(m.canSave.value) // no paycheck hours yet
        m.setPaycheckHours("80")
        assertTrue(m.canSave.value); assertTrue(m.save())
        assertEquals(
            PaySettings(PayType.PAYCHECK, BigDecimal("1240"), paycheckHours = BigDecimal("80")),
            store.settings,
        )
    }

    @Test fun monthlyFieldsStartEmptyAfterSavingHourly() = runTest {
        val store = FakeSettingsStore(null); val m = SettingsModel(store); m.load()
        m.setPayType(PayType.PAYCHECK); m.setAmount("1240"); m.setPaycheckHours("80"); assertTrue(m.save())
        val reopened = SettingsModel(store); reopened.load(); reopened.setPayType(PayType.MONTHLY)
        val draft = reopened.draft.value
        assertEquals("", draft.daysPerWeekText); assertEquals("", draft.hoursPerDayText)
        assertTrue(draft.daysPerWeekNeeded); assertFalse(reopened.canSave.value)
    }

    @Test fun invalidDoesNotSave() = runTest {
        val store = FakeSettingsStore(null); val m = SettingsModel(store); m.load()
        m.setHoursPerDay("8"); m.setDaysPerWeek("5")
        m.setAmount("0"); assertFalse(m.save()); assertNull(store.settings)
    }

    @Test fun storeFailureIsReportedAndClearedByEdit() = runTest {
        val failing = FakeSettingsStore(saveError = java.io.IOException("disk full"))
        val m = SettingsModel(failing); m.load(); m.setAmount("2200")
        m.setHoursPerDay("8"); m.setDaysPerWeek("5"); assertTrue(m.canSave.value)
        assertFalse(m.save()); assertEquals(SaveState.FAILED, m.saveState.value)
        m.setAmount("2300"); assertEquals(SaveState.IDLE, m.saveState.value)
    }

    @Test fun invalidDraftIsNotReportedAsStoreFailure() = runTest {
        val m = SettingsModel(FakeSettingsStore(null)); m.load()
        assertFalse(m.save()); assertEquals(SaveState.IDLE, m.saveState.value)
    }
}
