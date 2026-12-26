package io.github.davidnwogu.timecost.calc

import io.github.davidnwogu.timecost.core.PadKey.D0
import io.github.davidnwogu.timecost.core.PadKey.D1
import io.github.davidnwogu.timecost.core.PadKey.D2
import io.github.davidnwogu.timecost.core.PadKey.D5
import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.core.PayType
import io.github.davidnwogu.timecost.fakes.FakeSettingsStore
import kotlinx.coroutines.test.runTest
import java.math.BigDecimal
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private val monthly = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 5)

class CalculatorModelTest {
    @Test fun resultUpdatesPerKey() = runTest {
        val m = CalculatorModel(FakeSettingsStore(monthly), Locale.US); m.reload()
        listOf(D1, D2, D0).forEach(m::press)
        assertEquals(CalculatorUi("$ 120", "1 day 1 h 27 min", needsSetup = false), m.ui.value)
    }

    @Test fun noResultForZero() = runTest {
        val m = CalculatorModel(FakeSettingsStore(monthly), Locale.US); m.reload()
        m.press(D0); assertNull(m.ui.value.result)
    }

    @Test fun firstRunAutoOpensSettingsOnce() = runTest {
        val m = CalculatorModel(FakeSettingsStore(null), Locale.US)
        assertTrue(m.reload()); assertFalse(m.reload())
        assertTrue(m.ui.value.needsSetup); m.press(D5); assertNull(m.ui.value.result)
    }

    @Test fun settingsChangeKeepsPriceAndRecalculates() = runTest {
        val store = FakeSettingsStore(monthly); val m = CalculatorModel(store, Locale.US); m.reload()
        listOf(D1, D2, D0).forEach(m::press)
        store.settings = PaySettings(PayType.PAYCHECK, BigDecimal("1400"), BigDecimal("8"), paycheckHours = BigDecimal("80"))
        m.reload()
        assertEquals("$ 120", m.ui.value.priceDisplay); assertEquals("6 h 51 min", m.ui.value.result)
    }

    @Test fun hourlyResultHasNoDays() = runTest {
        // 15.50 an hour: 1200 takes 4645 min. Hours per day left over from monthly pay are ignored.
        val hourly = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("8"), paycheckHours = BigDecimal("80"))
        val m = CalculatorModel(FakeSettingsStore(hourly), Locale.US); m.reload()
        listOf(D1, D2, D0, D0).forEach(m::press)
        assertEquals("77 h 25 min", m.ui.value.result)
    }

    @Test fun firstRunThenSavedSettings() = runTest {
        val store = FakeSettingsStore(null); val m = CalculatorModel(store, Locale.US)
        m.reload()
        assertTrue(m.ui.value.needsSetup)
        store.settings = monthly
        assertFalse(m.reload())
        assertFalse(m.ui.value.needsSetup)
        listOf(D1, D2, D0).forEach(m::press)
        assertEquals("1 day 1 h 27 min", m.ui.value.result)
    }

    @Test fun tinyAmountDoesNotCrash() = runTest {
        val tiny = PaySettings(PayType.PAYCHECK, BigDecimal("1E-10"), BigDecimal("8"), paycheckHours = BigDecimal.ONE)
        val m = CalculatorModel(FakeSettingsStore(tiny), Locale.US); m.reload()
        repeat(9) { m.press(D5) }; assertNull(m.ui.value.result)
    }
}
