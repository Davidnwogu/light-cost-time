package com.davidnwogu.costtime.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import com.davidnwogu.costtime.AppGraph
import com.davidnwogu.costtime.core.PayType
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextField
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import com.thelightphone.sdk.ui.lightClickable
import kotlinx.coroutines.launch

private const val EMPTY = "0"

class SettingsViewModel(val model: SettingsModel) : LightViewModel<Unit>() {
    private var loaded = false

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        super.onScreenShow(screen)
        // Shown again after the number editor closes: load once so edits aren't overwritten.
        if (loaded) return
        loaded = true
        viewModelScope.launch { model.load() }
    }

    // goBack clears this screen's ViewModelStore, cancelling a pending save; edit() keeps the
    // number editor from covering this screen mid-save, so onDone only runs while it's on top.
    fun save(onDone: () -> Unit) {
        viewModelScope.launch { if (model.save()) onDone() }
    }
}

class SettingsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SettingsViewModel>(sealedActivity) {

    override val viewModelClass: Class<SettingsViewModel>
        get() = SettingsViewModel::class.java

    override fun createViewModel() =
        SettingsViewModel(SettingsModel(AppGraph.settingsStore(lightContext.dataStore)))

    private fun edit(
        label: String,
        current: String,
        onResult: (String) -> Unit,
        allowDecimal: Boolean = true,
    ) {
        // While a save is being written, stay here so the save can close this screen.
        if (viewModel.model.saveState.value == SaveState.SAVING) return
        navigateTo(
            screenFactory = { NumberEditorScreen(it, label, current, allowDecimal) },
            resultCallback = { onResult(it) },
        )
    }

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val draft by viewModel.model.draft.collectAsState()
        val amountInvalid by viewModel.model.amountInvalid.collectAsState()
        val canSave by viewModel.model.canSave.collectAsState()
        val saveState by viewModel.model.saveState.collectAsState()
        val model = viewModel.model
        val amountLabel =
            if (draft.payType == PayType.MONTHLY) "Monthly net salary" else "Take-home per paycheck"

        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(
                        icon = LightIcons.BACK,
                        onClick = { goBack(null) },
                    ),
                    center = LightTopBarCenter.Text("Settings"),
                    rightButton = LightBarButton.Text(
                        text = "Save",
                        enabled = canSave && saveState != SaveState.SAVING,
                        onClick = { viewModel.save { goBack(null) } },
                    ),
                )
                Column(modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp())) {
                    if (saveState == SaveState.FAILED) {
                        LightText(
                            text = "Couldn't save your settings. Try again.",
                            variant = LightTextVariant.Detail,
                        )
                    }
                    PayTypeRow("Monthly net salary", draft.payType == PayType.MONTHLY) {
                        model.setPayType(PayType.MONTHLY)
                    }
                    PayTypeRow("Paid hourly", draft.payType == PayType.PAYCHECK) {
                        model.setPayType(PayType.PAYCHECK)
                    }
                    // LightTextField draws a placeholder exactly like a real value, so an example
                    // such as "80" looks already entered. Empty fields show 0 instead.
                    LightTextField(
                        label = amountLabel,
                        value = draft.amountText,
                        placeholder = EMPTY,
                        onClick = { edit(amountLabel, draft.amountText, model::setAmount) },
                    )
                    if (amountInvalid) {
                        LightText(
                            text = "Type digits only, e.g. 2200 or 2200.50",
                            variant = LightTextVariant.Detail,
                            lighten = true,
                        )
                    }
                    if (draft.payType == PayType.PAYCHECK) {
                        LightTextField(
                            label = "Hours on that paycheck",
                            value = draft.paycheckHoursText,
                            placeholder = EMPTY,
                            onClick = {
                                edit("Hours on that paycheck", draft.paycheckHoursText, model::setPaycheckHours)
                            },
                        )
                        if (draft.paycheckHoursNeeded) {
                            LightText(
                                text = "Enter the hours this pay covers, e.g. 80",
                                variant = LightTextVariant.Detail,
                                lighten = true,
                            )
                        }
                    }
                    LightTextField(
                        label = "Hours per workday / shift",
                        value = draft.hoursPerDayText,
                        placeholder = EMPTY,
                        onClick = {
                            edit("Hours per workday / shift", draft.hoursPerDayText, model::setHoursPerDay)
                        },
                    )
                    if (draft.payType == PayType.MONTHLY) {
                        LightTextField(
                            label = "Days per week",
                            value = draft.daysPerWeekText,
                            placeholder = EMPTY,
                            onClick = {
                                edit("Days per week", draft.daysPerWeekText, model::setDaysPerWeek, allowDecimal = false)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PayTypeRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .lightClickable { onClick() }
            .padding(vertical = 0.75f.gridUnitsAsDp()),
        horizontalArrangement = Arrangement.spacedBy(1f.gridUnitsAsDp()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LightIcon(icon = if (selected) LightIcons.SELECT_ON else LightIcons.SELECT_OFF)
        LightText(text = label, variant = LightTextVariant.Copy)
    }
}
