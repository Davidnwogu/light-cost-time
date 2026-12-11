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

class SettingsViewModel(val model: SettingsModel) : LightViewModel<Unit>() {
    private var loaded = false

    // goBack pops whatever screen is on top, so only leave while this one is showing.
    private var visible = false

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        super.onScreenShow(screen)
        visible = true
        // Shown again after the number editor closes: load once so edits aren't overwritten.
        if (loaded) return
        loaded = true
        viewModelScope.launch { model.load() }
    }

    override fun onScreenHide(screen: SimpleLightScreen<Unit>) {
        super.onScreenHide(screen)
        visible = false
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch { if (model.save() && visible) onDone() }
    }
}

class SettingsScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, SettingsViewModel>(sealedActivity) {

    override val viewModelClass: Class<SettingsViewModel>
        get() = SettingsViewModel::class.java

    override fun createViewModel() =
        SettingsViewModel(SettingsModel(AppGraph.settingsStore(lightContext.dataStore)))

    private fun edit(label: String, current: String, onResult: (String) -> Unit) {
        // While a save is being written, stay here so the save can close this screen.
        if (viewModel.model.saving.value) return
        navigateTo(
            screenFactory = { NumberEditorScreen(it, label, current) },
            resultCallback = { onResult(it) },
        )
    }

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val draft by viewModel.model.draft.collectAsState()
        val amountInvalid by viewModel.model.amountInvalid.collectAsState()
        val canSave by viewModel.model.canSave.collectAsState()
        val saving by viewModel.model.saving.collectAsState()
        val saveFailed by viewModel.model.saveFailed.collectAsState()
        val model = viewModel.model
        val amountLabel =
            if (draft.payType == PayType.MONTHLY) "Monthly net salary" else "Hourly net rate"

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
                        enabled = canSave && !saving,
                        onClick = { viewModel.save { goBack(null) } },
                    ),
                )
                Column(modifier = Modifier.padding(horizontal = 1f.gridUnitsAsDp())) {
                    if (saveFailed) {
                        LightText(
                            text = "Couldn't save your settings. Try again.",
                            variant = LightTextVariant.Detail,
                        )
                    }
                    PayTypeRow("Monthly net salary", draft.payType == PayType.MONTHLY) {
                        model.setPayType(PayType.MONTHLY)
                    }
                    PayTypeRow("Hourly net rate", draft.payType == PayType.HOURLY) {
                        model.setPayType(PayType.HOURLY)
                    }
                    LightTextField(
                        label = amountLabel,
                        value = draft.amountText,
                        placeholder = "0",
                        onClick = { edit(amountLabel, draft.amountText, model::setAmount) },
                    )
                    if (amountInvalid) {
                        LightText(
                            text = "Type digits only, e.g. 2200 or 2200.50",
                            variant = LightTextVariant.Detail,
                            lighten = true,
                        )
                    }
                    LightTextField(
                        label = "Hours per workday / shift",
                        value = draft.hoursPerDayText,
                        placeholder = "8",
                        onClick = {
                            edit("Hours per workday / shift", draft.hoursPerDayText, model::setHoursPerDay)
                        },
                    )
                    if (draft.payType == PayType.MONTHLY) {
                        LightTextField(
                            label = "Days per week",
                            value = draft.daysPerWeekText,
                            placeholder = "5",
                            onClick = { edit("Days per week", draft.daysPerWeekText, model::setDaysPerWeek) },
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
