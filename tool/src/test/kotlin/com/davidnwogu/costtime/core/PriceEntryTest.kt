package com.davidnwogu.costtime.core

import com.davidnwogu.costtime.core.PadKey.*
import java.math.BigDecimal
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PriceEntryTest {
    private fun type(vararg keys: PadKey) = keys.fold(PriceEntry()) { e, k -> e.press(k) }

    @Test fun leadingDotBecomesZeroDot() = assertEquals("0.", type(DOT).text)
    @Test fun leadingZerosCollapse() = assertEquals("7", type(D0, D0, D7).text)
    @Test fun singleZeroStays() = assertEquals("0", type(D0, D0).text)
    @Test fun secondDotIgnored() = assertEquals("12.3", type(D1, D2, DOT, D3, DOT).text)
    @Test fun twoDecimalsMax() = assertEquals("1.23", type(D1, DOT, D2, D3, D4).text)
    @Test fun nineIntegerDigitsMax() = assertEquals("999999999", type(*Array(10) { D9 }).text)
    @Test fun backspace() {
        assertEquals("", type(BACKSPACE).text)
        assertEquals("0", type(DOT, BACKSPACE).text)
        assertEquals("12", type(D1, D2, D3, BACKSPACE).text)
    }
    @Test fun zeroAmountsAreNull() {
        listOf(type(), type(D0), type(DOT), type(D0, DOT, D0, D0)).forEach { assertNull(it.amount) }
        assertEquals(BigDecimal("12.5"), type(D1, D2, DOT, D5).amount)
    }
    @Test fun displayUs() {
        assertEquals("$ 1,299.5", formatPriceDisplay("1299.5", Locale.US))
        assertEquals("$ 0", formatPriceDisplay("", Locale.US))
        assertEquals("$ 0.", formatPriceDisplay("0.", Locale.US))
    }
    @Test fun displayGermany() = assertEquals("€ 1.299,5", formatPriceDisplay("1299.5", Locale.GERMANY))
    @Test fun displayCountryWithoutCurrency() {
        assertEquals("1,299.5", formatPriceDisplay("1299.5", Locale("en", "AQ")))
    }
    @Test fun displayNoCurrency() = assertEquals("1,299.5", formatPriceDisplay("1299.5", Locale.ROOT))
    @Test fun separators() {
        assertEquals('.', decimalSeparator(Locale.US)); assertEquals(',', decimalSeparator(Locale.GERMANY))
    }
}
