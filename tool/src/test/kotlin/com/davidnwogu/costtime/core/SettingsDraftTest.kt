package com.davidnwogu.costtime.core

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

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

    @Test fun hourlyIgnoresDaysPerWeek() {
        assertNotNull(SettingsDraft(PayType.HOURLY, "17.5", "12", daysPerWeekText = "").toSettings())
    }

    @Test fun draftRoundTrip() {
        val s = PaySettings(PayType.HOURLY, BigDecimal("17.5"), BigDecimal("12"))
        assertEquals(s, SettingsDraft.from(s).toSettings())
    }
}
