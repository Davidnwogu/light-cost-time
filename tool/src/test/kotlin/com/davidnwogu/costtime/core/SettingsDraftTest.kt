package com.davidnwogu.costtime.core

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
        SettingsDraft(amountText = "2200").toSettings())

    private fun paycheck(take: String = "1240", hours: String = "80", days: String = "5") =
        SettingsDraft(PayType.PAYCHECK, take, "8", days, paycheckHoursText = hours)

    @Test fun commaDecimal() = assertEquals(BigDecimal("7.5"),
        SettingsDraft(PayType.PAYCHECK, "17,50", "7,5", paycheckHoursText = "80").toSettings()?.hoursPerDay)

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
        val s = SettingsDraft(amountText = "2200", paycheckHoursText = "abc").toSettings()
        assertNotNull(s); assertNull(s.paycheckHours)
    }

    @Test fun rejectsBadInput() {
        listOf(
            SettingsDraft(amountText = ""), SettingsDraft(amountText = "0"),
            SettingsDraft(amountText = "abc"), SettingsDraft(amountText = "-3"),
            SettingsDraft(amountText = "2200", hoursPerDayText = "0"),
            SettingsDraft(amountText = "2200", hoursPerDayText = "25"),
            SettingsDraft(amountText = "2200", hoursPerDayText = "0.001"),
            SettingsDraft(amountText = "2200", daysPerWeekText = "0"),
            SettingsDraft(amountText = "2200", daysPerWeekText = "8"),
            SettingsDraft(amountText = "2200", daysPerWeekText = "4.5"),
        ).forEach { assertNull(it.toSettings(), it.toString()) }
    }

    @Test fun paycheckBlankDaysDefaultsToFive() {
        assertEquals(5, paycheck(days = "").toSettings()?.daysPerWeek)
        assertEquals(5, paycheck(days = "9").toSettings()?.daysPerWeek)
    }

    @Test fun paycheckKeepsValidDaysPerWeek() {
        assertEquals(3, paycheck(days = "3").toSettings()?.daysPerWeek)
    }

    @Test fun rejectsNonPlainOrOutOfRangeAmounts() {
        listOf("1e-3", "1e3", "1E3", "0.001", "0.009", "1234567890", "+5", "1 000", "12.34567")
            .forEach { assertNull(SettingsDraft(amountText = it).toSettings(), it) }
    }

    @Test fun acceptsPlainAmounts() {
        listOf("0.01", "12.6923", "2200", "2200,5", "2200.50", "17.5", "999999999.99")
            .forEach { assertNotNull(SettingsDraft(amountText = it).toSettings(), it) }
    }

    @Test fun rejectsThousandsSeparators() {
        listOf("2,200", "2.200", "1,234,567", "1.234.567", "1,234.56")
            .forEach { assertNull(SettingsDraft(amountText = it).toSettings(), it) }
    }

    @Test fun amountValidFlag() {
        assertTrue(SettingsDraft(amountText = "2200").amountValid)
        assertFalse(SettingsDraft(amountText = "2,200").amountValid)
    }

    @Test fun draftRoundTrip() {
        val s = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), BigDecimal("12"), paycheckHours = BigDecimal("79.5"))
        assertEquals(s, SettingsDraft.from(s).toSettings())
        val m = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 4)
        assertEquals(m, SettingsDraft.from(m).toSettings())
    }

    @Test fun paycheckHoursNeededOnlyWhilePaycheckHoursAreMissingOrInvalid() {
        val draft = SettingsDraft(payType = PayType.PAYCHECK, amountText = "1240")
        assertTrue(draft.paycheckHoursNeeded)
        assertTrue(draft.copy(paycheckHoursText = "745").paycheckHoursNeeded)
        assertFalse(draft.copy(paycheckHoursText = "80").paycheckHoursNeeded)
        assertFalse(draft.copy(payType = PayType.MONTHLY).paycheckHoursNeeded)
    }
}
