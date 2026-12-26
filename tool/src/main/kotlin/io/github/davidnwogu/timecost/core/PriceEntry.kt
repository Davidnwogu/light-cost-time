package io.github.davidnwogu.timecost.core

import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Currency
import java.util.Locale

enum class PadKey { D0, D1, D2, D3, D4, D5, D6, D7, D8, D9, DOT, BACKSPACE }

private const val MAX_INTEGER_DIGITS = 9
private const val MAX_FRACTION_DIGITS = 2

/** Price being typed on the number pad. [text] always uses `.` as the decimal separator. */
data class PriceEntry(val text: String = "") {

    fun press(key: PadKey): PriceEntry = when (key) {
        PadKey.BACKSPACE -> PriceEntry(text.dropLast(1))
        PadKey.DOT -> when {
            '.' in text -> this
            text.isEmpty() -> PriceEntry("0.")
            else -> PriceEntry("$text.")
        }
        else -> pressDigit(key.ordinal.digitToChar())
    }

    private fun pressDigit(digit: Char): PriceEntry {
        val dot = text.indexOf('.')
        if (dot >= 0) {
            return if (text.length - dot - 1 >= MAX_FRACTION_DIGITS) this else PriceEntry(text + digit)
        }
        if (text == "0") return PriceEntry(digit.toString())
        return if (text.length >= MAX_INTEGER_DIGITS) this else PriceEntry(text + digit)
    }

    val amount: BigDecimal?
        get() {
            if (text.isEmpty()) return null
            val value = BigDecimal(text.removeSuffix("."))
            return if (value.signum() == 0) null else value
        }

    companion object {
        private val PLAIN_NUMBER = Regex("""\d*(\.\d*)?""")

        /** Starts from a saved value (`.` or `,` separator); anything else starts empty. */
        fun of(saved: String): PriceEntry {
            val t = saved.trim().replace(',', '.')
            return PriceEntry(if (PLAIN_NUMBER.matches(t)) t else "")
        }
    }
}

fun decimalSeparator(locale: Locale): Char = DecimalFormatSymbols.getInstance(locale).decimalSeparator

/** [text] in the locale's decimal separator, with no grouping or currency. */
fun formatNumberDisplay(text: String, locale: Locale): String =
    text.ifEmpty { "0" }.replace('.', decimalSeparator(locale))

fun formatPriceDisplay(text: String, locale: Locale): String {
    val symbols = DecimalFormatSymbols.getInstance(locale)
    val dot = text.indexOf('.')
    val integer = (if (dot >= 0) text.substring(0, dot) else text).ifEmpty { "0" }
    val grouped = integer.reversed().chunked(3).joinToString(symbols.groupingSeparator.toString()).reversed()
    val fraction = if (dot >= 0) symbols.decimalSeparator + text.substring(dot + 1) else ""
    val symbol = try {
        Currency.getInstance(locale)?.getSymbol(locale)
    } catch (e: IllegalArgumentException) {
        null
    }
    return (if (symbol != null) "$symbol " else "") + grouped + fraction
}
