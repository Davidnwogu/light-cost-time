package com.davidnwogu.costtime

import androidx.compose.foundation.background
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
import com.davidnwogu.costtime.calc.CalculatorModel
import com.davidnwogu.costtime.calc.NumberPad
import com.davidnwogu.costtime.settings.SettingsScreen
import com.davidnwogu.costtime.core.decimalSeparator
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightIcon
import com.thelightphone.sdk.ui.LightIcons
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.LightTheme
import com.thelightphone.sdk.ui.LightThemeController
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.LightTopBar
import com.thelightphone.sdk.ui.LightTopBarCenter
import com.thelightphone.sdk.ui.gridUnitsAsDp
import kotlinx.coroutines.launch
import java.util.Locale

class CalculatorViewModel(val model: CalculatorModel) : LightViewModel<Unit>() {
    // Set from show/hide: if the user already left (e.g. tapped Settings) while settings were
    // loading, don't push a second screen on top of theirs.
    private var visible = false

    override fun onScreenShow(screen: SimpleLightScreen<Unit>) {
        super.onScreenShow(screen)
        visible = true
        viewModelScope.launch {
            if (model.reload() && visible) openSettings(screen)
        }
    }

    override fun onScreenHide(screen: SimpleLightScreen<Unit>) {
        super.onScreenHide(screen)
        visible = false
    }

    private fun openSettings(screen: SimpleLightScreen<Unit>) {
        screen.navigateTo<Unit>({ SettingsScreen(it) })
    }
}

@InitialScreen
class CalculatorScreen(sealedActivity: SealedLightActivity) :
    LightScreen<Unit, CalculatorViewModel>(sealedActivity) {

    override val viewModelClass: Class<CalculatorViewModel>
        get() = CalculatorViewModel::class.java

    override fun createViewModel() = CalculatorViewModel(
        CalculatorModel(AppGraph.settingsStore(lightContext.dataStore), Locale.getDefault())
    )

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        val ui by viewModel.model.ui.collectAsState()
        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack(null) }),
                    center = LightTopBarCenter.Text("Cost in time"),
                    rightButton = LightBarButton.LightIcon(
                        icon = LightIcons.SETTINGS,
                        onClick = { navigateTo<Unit>({ SettingsScreen(it) }) },
                    ),
                )
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 1f.gridUnitsAsDp())) {
                    LightText(text = ui.priceDisplay, variant = LightTextVariant.Heading)
                    if (ui.needsSetup) {
                        // The settings icon, not the ⚙ character: the LightOS font draws ⚙
                        // differently from the top bar's icon.
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LightText(text = "Set your pay in", variant = LightTextVariant.Copy)
                            LightIcon(
                                icon = LightIcons.SETTINGS,
                                size = 1.5f,
                                modifier = Modifier.padding(start = 0.5f.gridUnitsAsDp()),
                            )
                        }
                    } else {
                        LightText(
                            text = ui.result?.let { "$it of work" } ?: " ",
                            variant = LightTextVariant.Copy,
                        )
                    }
                }
                NumberPad(
                    decimalSeparator = decimalSeparator(Locale.getDefault()),
                    onKey = viewModel.model::press,
                    modifier = Modifier.weight(1f).padding(1f.gridUnitsAsDp()),
                )
            }
        }
    }
}
