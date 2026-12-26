package io.github.davidnwogu.timecost.core

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class SettingsDraftTest {
    @Test fun validMonthly() = assertEquals(
        PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 5),
        monthly("2200").toSettings())

    private fun monthly(amount: String, hours: String = "8", days: String = "5") =
        SettingsDraft(PayType.MONTHLY, amount, hours, days)

    private fun paycheck(take: String = "1240", hours: String = "80", days: String = "5") =
        SettingsDraft(PayType.PAYCHECK, take, "8", days, paycheckHoursText = hours)

    @Test fun commaDecimal() = assertEquals(BigDecimal("7.5"),
        monthly("2200", hours = "7,5").toSettings()?.hoursPerDay)

    @Test fun validPaycheck() = assertEquals(
        PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("8"), 5, BigDecimal("80")),
        paycheck().toSettings())

    @Test fun paycheckHoursAcceptsDecimals() =
        assertEquals(BigDecimal("79.5"), paycheck(hours = "79,5").toSettings()?.paycheckHours)

    @Test fun paycheckNeedsValidHours() {
        listOf("", "0", "abc", "-8", "745").forEach { assertNull(paycheck(hours = it).toSettings(), it) }
        listOf("0.1", "744").forEach { assertNotNull(paycheck(hours = it).toSettings(), it) }
    }

    @Test fun monthlyIgnoresPaycheckHours() {
        val s = monthly("2200").copy(paycheckHoursText = "abc").toSettings()
        assertNotNull(s); assertNull(s.paycheckHours)
    }

    @Test fun rejectsBadInput() {
        listOf(
            monthly(""), monthly("0"),
            monthly("abc"), monthly("-3"),
            monthly("2200", hours = "0"),
            monthly("2200", hours = "25"),
            monthly("2200", hours = "0.001"),
            monthly("2200", days = "0"),
            monthly("2200", days = "8"),
            monthly("2200", days = "4.5"),
        ).forEach { assertNull(it.toSettings(), it.toString()) }
    }

    @Test fun paycheckDoesNotMakeUpDaysPerWeek() {
        listOf("", "9").forEach {
            val s = paycheck(days = it).toSettings()
            assertNotNull(s, it); assertNull(s.daysPerWeek, it)
        }
    }

    @Test fun paycheckDoesNotNeedHoursPerDay() {
        listOf("", "0", "25").forEach {
            val draft = paycheck().copy(hoursPerDayText = it)
            assertFalse(draft.hoursPerDayNeeded, it)
            assertNotNull(draft.toSettings(), it)
        }
    }

    @Test fun paycheckKeepsValidHoursPerDay() {
        // So that switching back to monthly pay doesn't lose it.
        assertEquals(BigDecimal("12"), paycheck().copy(hoursPerDayText = "12").toSettings()?.hoursPerDay)
    }

    @Test fun paycheckKeepsValidDaysPerWeek() {
        assertEquals(3, paycheck(days = "3").toSettings()?.daysPerWeek)
    }

    @Test fun rejectsNonPlainOrOutOfRangeAmounts() {
        listOf("1e-3", "1e3", "1E3", "0.001", "0.009", "1234567890", "+5", "1 000", "12.34567")
            .forEach { assertNull(monthly(it).toSettings(), it) }
    }

    @Test fun acceptsPlainAmounts() {
        listOf("0.01", "12.6923", "2200", "2200,5", "2200.50", "17.5", "999999999.99")
            .forEach { assertNotNull(monthly(it).toSettings(), it) }
    }

    @Test fun rejectsThousandsSeparators() {
        listOf("2,200", "2.200", "1,234,567", "1.234.567", "1,234.56")
            .forEach { assertNull(monthly(it).toSettings(), it) }
    }

    @Test fun draftRoundTrip() {
        val s = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("12"), paycheckHours = BigDecimal("79.5"))
        assertEquals(s, SettingsDraft.from(s).toSettings())
        val m = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 4)
        assertEquals(m, SettingsDraft.from(m).toSettings())
    }

    @Test fun everyFieldStartsEmptyAndNeeded() {
        val draft = SettingsDraft()
        assertEquals(listOf("", "", "", ""),
            listOf(draft.amountText, draft.hoursPerDayText, draft.daysPerWeekText, draft.paycheckHoursText))
        assertTrue(draft.amountNeeded && draft.hoursPerDayNeeded && draft.daysPerWeekNeeded)
        assertTrue(SettingsDraft(PayType.PAYCHECK).paycheckHoursNeeded)
    }

    @Test fun fieldsAreNeededWhileZeroOrOutOfRange() {
        val m = monthly("2200"); val p = paycheck()
        assertFalse(m.amountNeeded || m.hoursPerDayNeeded || m.daysPerWeekNeeded)
        assertFalse(p.amountNeeded || p.hoursPerDayNeeded || p.paycheckHoursNeeded)
        listOf("0", "2,200").forEach { assertTrue(m.copy(amountText = it).amountNeeded, it) }
        listOf("0", "25").forEach { assertTrue(m.copy(hoursPerDayText = it).hoursPerDayNeeded, it) }
        listOf("0", "8").forEach { assertTrue(m.copy(daysPerWeekText = it).daysPerWeekNeeded, it) }
        listOf("0", "745").forEach { assertTrue(p.copy(paycheckHoursText = it).paycheckHoursNeeded, it) }
    }

    @Test fun onlyFieldsOfTheChosenPayTypeAreNeeded() {
        assertFalse(SettingsDraft(PayType.MONTHLY).paycheckHoursNeeded)
        assertFalse(SettingsDraft(PayType.PAYCHECK).daysPerWeekNeeded)
    }
}
