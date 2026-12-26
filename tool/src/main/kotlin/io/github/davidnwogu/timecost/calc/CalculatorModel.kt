package io.github.davidnwogu.timecost.calc

import io.github.davidnwogu.timecost.core.PadKey
import io.github.davidnwogu.timecost.core.PaySettings
import io.github.davidnwogu.timecost.core.PayType
import io.github.davidnwogu.timecost.core.PriceEntry
import io.github.davidnwogu.timecost.core.formatPriceDisplay
import io.github.davidnwogu.timecost.core.formatWorkTime
import io.github.davidnwogu.timecost.core.workMinutes
import io.github.davidnwogu.timecost.data.SettingsStore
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
                // Hourly pay isn't asked for a day's length, and shifts vary, so it shows no days.
                val dayLength = if (s.payType == PayType.MONTHLY) s.hoursPerDay else null
                formatWorkTime(workMinutes(amount, s), dayLength)
            } catch (e: ArithmeticException) {
                null
            }
        } else {
            null
        }
        return CalculatorUi(formatPriceDisplay(entry.text, locale), result, needsSetup = s == null)
    }
}
