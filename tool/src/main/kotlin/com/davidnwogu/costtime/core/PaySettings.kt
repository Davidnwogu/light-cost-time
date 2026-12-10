package com.davidnwogu.costtime.core

import java.math.BigDecimal

enum class PayType { MONTHLY, HOURLY }

data class PaySettings(
    val payType: PayType,
    val amount: BigDecimal,
    val hoursPerDay: BigDecimal,
    val daysPerWeek: Int = 5,
)
