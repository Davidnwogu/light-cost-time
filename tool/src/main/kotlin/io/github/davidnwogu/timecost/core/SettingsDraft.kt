package io.github.davidnwogu.timecost.core

import java.math.BigDecimal

data class SettingsDraft(
    val payType: PayType = PayType.MONTHLY,
    val amountText: String = "",
    val hoursPerDayText: String = "",
    val daysPerWeekText: String = "",
    val paycheckHoursText: String = "",
) {
    // Each is true while the chosen pay type uses that field and it is empty, 0 or out of range.
    val amountNeeded: Boolean get() = parseAmount(amountText) == null
    val hoursPerDayNeeded: Boolean
        get() = payType == PayType.MONTHLY && parseHoursPerDay(hoursPerDayText) == null
    val daysPerWeekNeeded: Boolean
        get() = payType == PayType.MONTHLY && parseDaysPerWeek(daysPerWeekText) == null
    val paycheckHoursNeeded: Boolean
        get() = payType == PayType.PAYCHECK && parsePaycheckHours(paycheckHoursText) == null

    /** Returns validated settings, or null if any field is invalid. */
    fun toSettings(): PaySettings? {
        val amount = parseAmount(amountText) ?: return null
        val hours = when (payType) {
            PayType.PAYCHECK -> parseHoursPerDay(hoursPerDayText)
            PayType.MONTHLY -> parseHoursPerDay(hoursPerDayText) ?: return null
        }
        val days = when (payType) {
            PayType.PAYCHECK -> parseDaysPerWeek(daysPerWeekText)
            PayType.MONTHLY -> parseDaysPerWeek(daysPerWeekText) ?: return null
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

        private fun parseHoursPerDay(text: String): BigDecimal? =
            parse(text)?.takeIf { it >= MIN_HOURS && it <= MAX_HOURS }

        private fun parseDaysPerWeek(text: String): Int? =
            text.trim().toIntOrNull()?.takeIf { it in 1..7 }

        private fun parsePaycheckHours(text: String): BigDecimal? =
            parse(text)?.takeIf { it >= MIN_HOURS && it <= MAX_PAYCHECK_HOURS }

        fun from(s: PaySettings) = SettingsDraft(
            payType = s.payType,
            amountText = s.amount.toPlainString(),
            hoursPerDayText = s.hoursPerDay?.toPlainString() ?: "",
            daysPerWeekText = s.daysPerWeek?.toString() ?: "",
            paycheckHoursText = s.paycheckHours?.toPlainString() ?: "",
        )
    }
}
