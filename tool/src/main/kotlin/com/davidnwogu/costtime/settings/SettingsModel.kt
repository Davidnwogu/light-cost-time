package com.davidnwogu.costtime.settings

import com.davidnwogu.costtime.core.PayType
import com.davidnwogu.costtime.core.SettingsDraft
import com.davidnwogu.costtime.data.SettingsStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SaveState { IDLE, SAVING, FAILED }

class SettingsModel(private val store: SettingsStore) {
    private val _draft = MutableStateFlow(SettingsDraft())
    val draft: StateFlow<SettingsDraft> = _draft.asStateFlow()

    private val _canSave = MutableStateFlow(false)
    val canSave: StateFlow<Boolean> = _canSave.asStateFlow()

    private val _amountInvalid = MutableStateFlow(false)
    val amountInvalid: StateFlow<Boolean> = _amountInvalid.asStateFlow()

    private val _saveState = MutableStateFlow(SaveState.IDLE)
    /**
     * SAVING while a save is being written (the screen blocks edits and saves meanwhile);
     * FAILED after the store refused a valid draft, until the next edit or save attempt.
     */
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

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
    fun setPaycheckHours(s: String) = update { it.copy(paycheckHoursText = s) }

    /** Returns true if the draft was valid and saved; false otherwise (including store failure). */
    suspend fun save(): Boolean {
        if (_saveState.value == SaveState.SAVING) return false
        val settings = _draft.value.toSettings() ?: return false
        _saveState.value = SaveState.SAVING
        return try {
            store.save(settings)
            _saveState.value = SaveState.IDLE
            true
        } catch (e: CancellationException) {
            _saveState.value = SaveState.IDLE
            throw e
        } catch (e: Exception) {
            _saveState.value = SaveState.FAILED
            false
        }
    }

    private fun update(transform: (SettingsDraft) -> SettingsDraft) {
        val next = transform(_draft.value)
        _draft.value = next
        if (_saveState.value == SaveState.FAILED) _saveState.value = SaveState.IDLE
        _canSave.value = next.toSettings() != null
        _amountInvalid.value = next.amountText.isNotBlank() && !next.amountValid
    }
}
