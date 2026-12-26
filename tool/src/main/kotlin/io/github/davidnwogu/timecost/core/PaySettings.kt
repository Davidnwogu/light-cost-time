package io.github.davidnwogu.timecost.core

import java.math.BigDecimal

/**
 * MONTHLY: [PaySettings.amount] is net monthly salary.
 * PAYCHECK: [PaySettings.amount] is take-home pay on one paycheck, earned over
 * [PaySettings.paycheckHours] hours (hourly workers rarely know their after-tax hourly rate).
 */
enum class PayType { MONTHLY, PAYCHECK }

data class PaySettings(
    val payType: PayType,
    val amount: BigDecimal,
    // Both are needed for MONTHLY; for PAYCHECK they are only kept in case the user switches back.
    val hoursPerDay: BigDecimal? = null,
    val daysPerWeek: Int? = null,
    /** Hours worked for [amount]; set for PAYCHECK only. */
    val paycheckHours: BigDecimal? = null,
)
