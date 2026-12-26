package io.github.davidnwogu.timecost.calc

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.davidnwogu.timecost.core.PadKey
import com.thelightphone.sdk.ui.LightText
import com.thelightphone.sdk.ui.LightTextVariant
import com.thelightphone.sdk.ui.lightClickable

private fun rows(sep: Char?): List<List<Pair<String, PadKey>?>> = listOf(
    listOf("1" to PadKey.D1, "2" to PadKey.D2, "3" to PadKey.D3),
    listOf("4" to PadKey.D4, "5" to PadKey.D5, "6" to PadKey.D6),
    listOf("7" to PadKey.D7, "8" to PadKey.D8, "9" to PadKey.D9),
    listOf(sep?.let { it.toString() to PadKey.DOT }, "0" to PadKey.D0, "⌫" to PadKey.BACKSPACE),
)

/** 4x3 number pad that fills the space it is given. A null [decimalSeparator] leaves that key blank. */
@Composable
fun NumberPad(decimalSeparator: Char?, onKey: (PadKey) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        rows(decimalSeparator).forEach { row ->
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                row.forEach { cell ->
                    if (cell == null) {
                        Box(modifier = Modifier.weight(1f).fillMaxSize())
                        return@forEach
                    }
                    val (label, key) = cell
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .lightClickable { onKey(key) },
                        contentAlignment = Alignment.Center,
                    ) {
                        LightText(text = label, variant = LightTextVariant.Heading)
                    }
                }
            }
        }
    }
}
