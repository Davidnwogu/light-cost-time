package com.davidnwogu.costtime.core

import java.math.BigDecimal

data class SettingsDraft(
    val payType: PayType = PayType.MONTHLY,
    val amountText: String = "",
    val hoursPerDayText: String = "8",
    val daysPerWeekText: String = "5",
) {
    /** Returns validated settings, or null if any field is invalid. */
    fun toSettings(): PaySettings? {
        val amount = parse(amountText) ?: return null
        if (amount.signum() <= 0) return null
        val hours = parse(hoursPerDayText) ?: return null
        if (hours < MIN_HOURS || hours > MAX_HOURS) return null
        val days = when (payType) {
            PayType.HOURLY -> 5
            PayType.MONTHLY -> daysPerWeekText.trim().toIntOrNull()?.takeIf { it in 1..7 } ?: return null
        }
        return PaySettings(payType, amount, hours, days)
    }

    companion object {
        private val MIN_HOURS = BigDecimal("0.1")
        private val MAX_HOURS = BigDecimal("24")

        private fun parse(text: String): BigDecimal? =
            text.trim().replace(',', '.').toBigDecimalOrNull()

        fun from(s: PaySettings) = SettingsDraft(
            payType = s.payType,
            amountText = s.amount.toPlainString(),
            hoursPerDayText = s.hoursPerDay.toPlainString(),
            daysPerWeekText = s.daysPerWeek.toString(),
        )
    }
}
