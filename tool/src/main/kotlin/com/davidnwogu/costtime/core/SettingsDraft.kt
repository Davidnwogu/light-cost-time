package com.davidnwogu.costtime.core

import java.math.BigDecimal

data class SettingsDraft(
    val payType: PayType = PayType.MONTHLY,
    val amountText: String = "",
    val hoursPerDayText: String = "8",
    val daysPerWeekText: String = "5",
    val paycheckHoursText: String = "",
) {
    val amountValid: Boolean get() = parseAmount(amountText) != null

    /** True while hourly pay is chosen but its paycheck hours are missing or out of range. */
    val paycheckHoursNeeded: Boolean
        get() = payType == PayType.PAYCHECK && parsePaycheckHours(paycheckHoursText) == null

    /** Returns validated settings, or null if any field is invalid. */
    fun toSettings(): PaySettings? {
        val amount = parseAmount(amountText) ?: return null
        val hours = parse(hoursPerDayText) ?: return null
        if (hours < MIN_HOURS || hours > MAX_HOURS) return null
        val days = when (payType) {
            PayType.PAYCHECK -> daysPerWeekText.trim().toIntOrNull()?.takeIf { it in 1..7 } ?: 5
            PayType.MONTHLY -> daysPerWeekText.trim().toIntOrNull()?.takeIf { it in 1..7 } ?: return null
        }
        val paycheckHours = when (payType) {
            PayType.PAYCHECK -> parsePaycheckHours(paycheckHoursText) ?: return null
            PayType.MONTHLY -> null
        }
        return PaySettings(payType, amount, hours, days, paycheckHours)
    }

    companion object {
        private val MIN_HOURS = BigDecimal("0.1")
        private val MAX_HOURS = BigDecimal("24")
        /** A month of round-the-clock hours: no paycheck covers more. */
        private val MAX_PAYCHECK_HOURS = BigDecimal("744")

        private val MIN_AMOUNT = BigDecimal("0.01")
        private val PLAIN_AMOUNT = Regex("""\d{1,9}([.,]\d{0,4})?""")
        private val THOUSANDS_LOOKALIKE = Regex("""\d+[.,]\d{3}""")

        /** Plain decimal only: no exponent/sign/spaces, one separator, not a thousands lookalike, >= 0.01. */
        private fun parseAmount(text: String): BigDecimal? {
            val t = text.trim()
            if (!PLAIN_AMOUNT.matches(t) || THOUSANDS_LOOKALIKE.matches(t)) return null
            val amount = t.replace(',', '.').toBigDecimalOrNull() ?: return null
            return amount.takeIf { it >= MIN_AMOUNT }
        }

        private fun parse(text: String): BigDecimal? =
            text.trim().replace(',', '.').toBigDecimalOrNull()

        private fun parsePaycheckHours(text: String): BigDecimal? =
            parse(text)?.takeIf { it >= MIN_HOURS && it <= MAX_PAYCHECK_HOURS }

        fun from(s: PaySettings) = SettingsDraft(
            payType = s.payType,
            amountText = s.amount.toPlainString(),
            hoursPerDayText = s.hoursPerDay.toPlainString(),
            daysPerWeekText = s.daysPerWeek.toString(),
            paycheckHoursText = s.paycheckHours?.toPlainString() ?: "",
        )
    }
}
