package io.github.robsonrjunior.afinador.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.robsonrjunior.afinador.tuning.Reading
import io.github.robsonrjunior.afinador.tuning.Tuning
import io.github.robsonrjunior.afinador.tuning.stringNumber
import io.github.robsonrjunior.afinador.ui.theme.AfinadorTheme
import io.github.robsonrjunior.afinador.ui.theme.DustyPink
import io.github.robsonrjunior.afinador.ui.theme.InTuneGreen
import io.github.robsonrjunior.afinador.ui.theme.InTuneZone
import io.github.robsonrjunior.afinador.ui.theme.Ivory
import io.github.robsonrjunior.afinador.ui.theme.RosewoodDark
import io.github.robsonrjunior.afinador.ui.theme.Spruce
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun TunerScreen(
    reading: Reading,
    tuning: Tuning,
    lockedString: Int?,
    onTuningChange: (Tuning) -> Unit,
    onLockString: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val note = reading.stringIndex?.let { tuning.strings[it].displayName } ?: "–"
        Text(note, fontSize = 84.sp, lineHeight = 90.sp, fontWeight = FontWeight.Bold, color = Ivory)
        Text(
            text = reading.hz?.let { String.format(Locale.forLanguageTag("pt-BR"), "%.1f Hz", it) } ?: " ",
            fontSize = 18.sp,
            color = DustyPink,
        )
        TuningNeedle(reading)
        Text(
            text = advice(reading, lockedString),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = if (reading.inTune) InTuneGreen else Ivory,
        )
    }
}

private fun advice(reading: Reading, lockedString: Int?): String {
    val cents = reading.cents
        ?: return if (lockedString != null) "Toque a ${stringNumber(lockedString)}ª corda" else "Toque uma corda"
    if (reading.inTune) return "Afinada!"
    val action = if (cents < 0) "Aperte a corda" else "Afrouxe a corda"
    return when {
        abs(cents) > 250 -> "Bem longe do tom. $action"
        abs(cents) < 15 -> "$action só um pouquinho"
        else -> action
    }
}

@Composable
private fun TuningNeedle(reading: Reading) {
    val target = (reading.cents ?: 0.0).coerceIn(-50.0, 50.0).toFloat() / 50f
    val position by animateFloatAsState(targetValue = target, label = "needle")
    Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(56.dp)) {
            val inset = 5.dp.toPx()
            val trackHeight = size.height - 2 * inset
            drawRoundRect(
                color = if (reading.inTune) InTuneGreen else RosewoodDark,
                topLeft = Offset(0f, inset),
                size = Size(size.width, trackHeight),
                cornerRadius = CornerRadius(12.dp.toPx()),
            )
            if (!reading.inTune) {
                drawRect(InTuneZone, Offset(size.width * 0.45f, inset), Size(size.width * 0.1f, trackHeight))
            }
            val needleWidth = 6.dp.toPx()
            val x = size.width / 2 + position * (size.width / 2 - needleWidth)
            drawRoundRect(
                color = if (reading.inTune) RosewoodDark else Spruce,
                topLeft = Offset(x - needleWidth / 2, 0f),
                size = Size(needleWidth, size.height),
                cornerRadius = CornerRadius(needleWidth / 2),
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("frouxa", fontSize = 15.sp, color = DustyPink)
            Text(
                text = reading.cents?.roundToInt()?.let { "${if (it > 0) "+" else ""}$it cents" } ?: "",
                fontSize = 15.sp,
                color = DustyPink,
            )
            Text("apertada", fontSize = 15.sp, color = DustyPink)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF3D101C, heightDp = 800)
@Composable
private fun TunerScreenPreview() {
    AfinadorTheme {
        TunerScreen(
            reading = Reading(stringIndex = 1, hz = 108.7, cents = -20.6, tunedStrings = setOf(0)),
            tuning = Tuning.STANDARD,
            lockedString = null,
            onTuningChange = {},
            onLockString = {},
        )
    }
}
