package com.davidnwogu.costtime.settings

import com.davidnwogu.costtime.core.PayType
import com.davidnwogu.costtime.core.SettingsDraft
import com.davidnwogu.costtime.data.SettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsModel(private val store: SettingsStore) {
    private val _draft = MutableStateFlow(SettingsDraft())
    val draft: StateFlow<SettingsDraft> = _draft.asStateFlow()

    private val _canSave = MutableStateFlow(false)
    val canSave: StateFlow<Boolean> = _canSave.asStateFlow()

    private val _amountInvalid = MutableStateFlow(false)
    val amountInvalid: StateFlow<Boolean> = _amountInvalid.asStateFlow()

    suspend fun load() {
        val existing = try {
            store.load()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        update { existing?.let(SettingsDraft::from) ?: SettingsDraft() }
    }

    fun setPayType(t: PayType) = update { it.copy(payType = t) }
    fun setAmount(s: String) = update { it.copy(amountText = s) }
    fun setHoursPerDay(s: String) = update { it.copy(hoursPerDayText = s) }
    fun setDaysPerWeek(s: String) = update { it.copy(daysPerWeekText = s) }

    /** Returns true if the draft was valid and saved; false otherwise (including store failure). */
    suspend fun save(): Boolean {
        val settings = _draft.value.toSettings() ?: return false
        return try {
            store.save(settings)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private fun update(transform: (SettingsDraft) -> SettingsDraft) {
        val next = transform(_draft.value)
        _draft.value = next
        _canSave.value = next.toSettings() != null
        _amountInvalid.value = next.amountText.isNotBlank() && !next.amountValid
    }
}
