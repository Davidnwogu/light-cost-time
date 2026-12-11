package com.davidnwogu.costtime.calc

import com.davidnwogu.costtime.core.PadKey
import com.davidnwogu.costtime.core.PaySettings
import com.davidnwogu.costtime.core.PriceEntry
import com.davidnwogu.costtime.core.formatPriceDisplay
import com.davidnwogu.costtime.core.formatWorkTime
import com.davidnwogu.costtime.core.workMinutes
import com.davidnwogu.costtime.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class CalculatorUi(
    val priceDisplay: String,
    val result: String?,
    val needsSetup: Boolean,
)

class CalculatorModel(
    private val store: SettingsStore,
    private val locale: Locale,
) {
    private var entry = PriceEntry()
    private var settings: PaySettings? = null
    private var autoOpened = false

    private val _ui = MutableStateFlow(compute())
    val ui: StateFlow<CalculatorUi> = _ui.asStateFlow()

    fun press(key: PadKey) {
        entry = entry.press(key)
        _ui.value = compute()
    }

    /** Reloads settings; returns true only the first time settings are missing (auto-open Settings). */
    suspend fun reload(): Boolean {
        settings = store.load()
        _ui.value = compute()
        if (settings == null && !autoOpened) {
            autoOpened = true
            return true
        }
        return false
    }

    private fun compute(): CalculatorUi {
        val s = settings
        val amount = entry.amount
        val result = if (s != null && amount != null) {
            try {
                formatWorkTime(workMinutes(amount, s), s.hoursPerDay)
            } catch (e: ArithmeticException) {
                null
            }
        } else {
            null
        }
        return CalculatorUi(formatPriceDisplay(entry.text, locale), result, needsSetup = s == null)
    }
}
