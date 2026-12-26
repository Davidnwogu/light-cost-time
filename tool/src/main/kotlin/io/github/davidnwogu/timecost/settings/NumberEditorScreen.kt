package io.github.davidnwogu.timecost.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import io.github.davidnwogu.timecost.calc.NumberPad
import io.github.davidnwogu.timecost.core.PriceEntry
import io.github.davidnwogu.timecost.core.decimalSeparator
import io.github.davidnwogu.timecost.core.formatNumberDisplay
import com.thelightphone.sdk.SealedLightActivity
import com.thelightphone.sdk.SimpleLightScreen
import com.thelightphone.sdk.ui.LightBarButton
import com.thelightphone.sdk.ui.LightBottomBar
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

/**
 * Number entry on the tool's own pad rather than the LightOS keyboard, so it opens on digits and
 * Submit stays visible (the keyboard app's numbers layer swaps Submit for a down arrow).
 * Returns the number with `.` as the decimal separator, or null on back.
 */
class NumberEditorScreen(
    sealedActivity: SealedLightActivity,
    private val title: String,
    private val initial: String,
    private val allowDecimal: Boolean = true,
) : SimpleLightScreen<String>(sealedActivity) {

    @Composable
    override fun Content() {
        val themeColors by LightThemeController.colors.collectAsState()
        var text by rememberSaveable { mutableStateOf(PriceEntry.of(initial).text) }
        val locale = Locale.getDefault()
        LightTheme(colors = themeColors) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(LightThemeTokens.colors.background),
            ) {
                LightTopBar(
                    leftButton = LightBarButton.LightIcon(icon = LightIcons.BACK, onClick = { goBack(null) }),
                    center = LightTopBarCenter.Text(title),
                )
                // Centred, unlike the calculator: this screen asks for one number, and the title,
                // pad and Submit around it are centred too.
                LightText(
                    text = formatNumberDisplay(text, locale),
                    variant = LightTextVariant.Heading,
                    align = TextAlign.Center,
                    lighten = text.isEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 1f.gridUnitsAsDp(), vertical = 1f.gridUnitsAsDp()),
                )
                NumberPad(
                    decimalSeparator = if (allowDecimal) decimalSeparator(locale) else null,
                    onKey = { text = PriceEntry(text).press(it).text },
                    modifier = Modifier.weight(1f).padding(1f.gridUnitsAsDp()),
                )
                LightBottomBar(
                    items = listOf(
                        LightBarButton.Text(text = "SUBMIT", onClick = { goBack(text.removeSuffix(".")) }),
                    ),
                )
            }
        }
    }
}
