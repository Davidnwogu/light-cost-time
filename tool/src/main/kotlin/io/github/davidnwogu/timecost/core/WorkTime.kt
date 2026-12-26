package io.github.davidnwogu.timecost.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

private val MINUTES_PER_HOUR = BigDecimal(60)
private val WEEKS_PER_YEAR = BigDecimal(52)
private val MONTHS_PER_YEAR = BigDecimal(12)

/** Minutes of work needed to earn [price], rounded half-up. Requires amount > 0. */
fun workMinutes(price: BigDecimal, settings: PaySettings): Long {
    val minutes = when (settings.payType) {
        // price / (take-home / hours) per hour
        PayType.PAYCHECK ->
            price.multiply(MINUTES_PER_HOUR)
                .multiply(requireNotNull(settings.paycheckHours))
                .divide(settings.amount, MathContext.DECIMAL128)
        // Single exact expression: monthly / (52/12 * daysPerWeek * hoursPerDay) per hour.
        PayType.MONTHLY ->
            price.multiply(MINUTES_PER_HOUR)
                .multiply(WEEKS_PER_YEAR)
                .multiply(BigDecimal(requireNotNull(settings.daysPerWeek)))
                .multiply(requireNotNull(settings.hoursPerDay))
                .divide(MONTHS_PER_YEAR.multiply(settings.amount), MathContext.DECIMAL128)
    }
    return minutes.setScale(0, RoundingMode.HALF_UP).longValueExact()
}

/** Formats [minutes] as days/hours/minutes, where a day is [hoursPerDay] hours; null means no days. */
fun formatWorkTime(minutes: Long, hoursPerDay: BigDecimal?): String {
    val dayMinutes = hoursPerDay?.multiply(MINUTES_PER_HOUR)
        ?.setScale(0, RoundingMode.HALF_UP)?.longValueExact()
    val days = if (dayMinutes == null) 0 else minutes / dayMinutes
    val rest = if (dayMinutes == null) minutes else minutes % dayMinutes
    val hours = rest / 60
    val mins = rest % 60
    val parts = buildList {
        if (days > 0) add(if (days == 1L) "1 day" else "$days days")
        if (hours > 0) add("$hours h")
        if (mins > 0) add("$mins min")
    }
    return if (parts.isEmpty()) "< 1 min" else parts.joinToString(" ")
}
