package io.github.davidnwogu.timecost

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.davidnwogu.timecost.calc.CalculatorModel
import io.github.davidnwogu.timecost.calc.NumberPad
import io.github.davidnwogu.timecost.settings.SettingsScreen
import io.github.davidnwogu.timecost.core.decimalSeparator
import com.thelightphone.sdk.InitialScreen
import com.thelightphone.sdk.LightScreen
import com.thelightphone.sdk.LightViewModel
import com.thelightphone.sdk.SealedLightActivity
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
import java.util.Locale

class CalculatorViewModel(val model: CalculatorModel) : LightViewModel<Unit>()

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
        // Runs each time this screen comes back on top, and is cancelled when another screen
        // covers it, so a slow load can't push Settings over a screen the user already opened.
        LaunchedEffect(Unit) {
            if (viewModel.model.reload()) navigateTo<Unit>({ SettingsScreen(it) })
        }
        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                // No back button: like the built-in tools, the phone's home button leaves the tool.
                LightTopBar(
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
