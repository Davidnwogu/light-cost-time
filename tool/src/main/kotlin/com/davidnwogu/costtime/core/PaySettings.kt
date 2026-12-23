package com.davidnwogu.costtime.core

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
    val hoursPerDay: BigDecimal,
    val daysPerWeek: Int = 5,
    /** Hours worked for [amount]; set for PAYCHECK only. */
    val paycheckHours: BigDecimal? = null,
)
