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

    @Test fun commaDecimal() = assertEquals(BigDecimal("7.5"),
        SettingsDraft(PayType.HOURLY, "17,50", "7,5").toSettings()?.hoursPerDay)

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

    @Test fun hourlyBlankDaysDefaultsToFive() {
        assertEquals(5, SettingsDraft(PayType.HOURLY, "17.5", "12", daysPerWeekText = "").toSettings()?.daysPerWeek)
        assertEquals(5, SettingsDraft(PayType.HOURLY, "17.5", "12", daysPerWeekText = "9").toSettings()?.daysPerWeek)
    }

    @Test fun hourlyKeepsValidDaysPerWeek() {
        assertEquals(3, SettingsDraft(PayType.HOURLY, "17.5", "12", daysPerWeekText = "3").toSettings()?.daysPerWeek)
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
        val s = PaySettings(PayType.HOURLY, BigDecimal("17.5"), BigDecimal("12"))
        assertEquals(s, SettingsDraft.from(s).toSettings())
    }
}
