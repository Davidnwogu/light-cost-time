package io.github.davidnwogu.timecost.core

import java.math.BigDecimal
import java.math.MathContext
import kotlin.test.Test
import kotlin.test.assertEquals

class WorkTimeTest {
    private val monthly = PaySettings(PayType.MONTHLY, BigDecimal("2200"), BigDecimal("8"), 5)
    // One hour on the paycheck makes the take-home an hourly rate.
    private val hourly = PaySettings(PayType.PAYCHECK, BigDecimal("17.50"), BigDecimal("8"), paycheckHours = BigDecimal.ONE)
    private val eight = BigDecimal("8")

    @Test fun monthlyExample() = assertEquals(567L, workMinutes(BigDecimal("120"), monthly))
    @Test fun hourlyExample() = assertEquals(411L, workMinutes(BigDecimal("120"), hourly))
    @Test fun paycheckExample() {
        // 1240 take-home for 80 hours = 15.50 an hour; 120 / 15.50 h = 464.5 min
        val paycheck = PaySettings(PayType.PAYCHECK, BigDecimal("1240"), eight, paycheckHours = BigDecimal("80"))
        assertEquals(465L, workMinutes(BigDecimal("120"), paycheck))
    }
    @Test fun equivalentRatesAgree() {
        // 2200 / (52/12 × 5 × 8) per hour, expressed exactly as an hourly rate
        val rate = BigDecimal("2200").multiply(BigDecimal("12"))
            .divide(BigDecimal("2080"), MathContext.DECIMAL128)
        assertEquals(
            workMinutes(BigDecimal("120"), monthly),
            workMinutes(BigDecimal("120"), hourly.copy(amount = rate)),
        )
    }
    @Test fun roundsHalfUp() = assertEquals(
        1L,
        workMinutes(BigDecimal("0.5"), hourly.copy(amount = BigDecimal("60"))),
    ) // exactly 0.5 min
    @Test fun extremeDoesNotOverflow() = assertEquals(
        5_999_999_999_940L,
        workMinutes(BigDecimal("999999999.99"), hourly.copy(amount = BigDecimal("0.01"))),
    )

    @Test fun formats() {
        assertEquals("< 1 min", formatWorkTime(0, eight))
        assertEquals("45 min", formatWorkTime(45, eight))
        assertEquals("1 h", formatWorkTime(60, eight))
        assertEquals("6 h 54 min", formatWorkTime(414, eight))
        assertEquals("1 day", formatWorkTime(480, eight))
        assertEquals("1 day 2 h", formatWorkTime(600, eight))
        assertEquals("1 day 1 h 27 min", formatWorkTime(567, eight))
        assertEquals("2 days 3 h 10 min", formatWorkTime(1150, eight))
        assertEquals("2 days", formatWorkTime(960, eight))
    }
    @Test fun formatsWithoutDays() {
        assertEquals("< 1 min", formatWorkTime(0, null))
        assertEquals("8 h", formatWorkTime(480, null))
        assertEquals("387 h 6 min", formatWorkTime(23226, null))
    }
    @Test fun shiftDays() {
        val twelve = BigDecimal("12")
        assertEquals("10 h", formatWorkTime(600, twelve))
        assertEquals("2 days 6 h", formatWorkTime(1800, twelve))
        assertEquals("1 day", formatWorkTime(450, BigDecimal("7.5")))
    }
}
