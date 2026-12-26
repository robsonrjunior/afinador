package io.github.robsonrjunior.afinador.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.robsonrjunior.afinador.tuning.Note
import io.github.robsonrjunior.afinador.tuning.Reading
import io.github.robsonrjunior.afinador.tuning.Tuning
import io.github.robsonrjunior.afinador.tuning.stringNumber
import io.github.robsonrjunior.afinador.ui.theme.AfinadorTheme
import io.github.robsonrjunior.afinador.ui.theme.DustyPink
import io.github.robsonrjunior.afinador.ui.theme.InTuneGreen
import io.github.robsonrjunior.afinador.ui.theme.InTuneZone
import io.github.robsonrjunior.afinador.ui.theme.Ivory
import io.github.robsonrjunior.afinador.ui.theme.RosewoodDark
import io.github.robsonrjunior.afinador.ui.theme.RosewoodLight
import io.github.robsonrjunior.afinador.ui.theme.Spruce
import io.github.robsonrjunior.afinador.ui.theme.WoodDark
import io.github.robsonrjunior.afinador.ui.theme.WoodMedium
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
        Headstock(reading, tuning, lockedString, onLockString)
        if (lockedString != null) {
            OutlinedButton(onClick = { onLockString(null) }) { Text("Voltar a detectar a corda sozinho") }
        } else {
            Text("Toque em uma nota acima para fixar a corda", fontSize = 15.sp, color = DustyPink)
        }
        TuningSelector(tuning, onTuningChange)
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

private const val DRAWING_WIDTH = 320f
private const val DRAWING_HEIGHT = 290f

private fun pegY(stringIndex: Int) = 215f - (if (stringIndex < 3) stringIndex else 5 - stringIndex) * 70f
private fun postX(stringIndex: Int) = if (stringIndex < 3) 118f + stringIndex * 10f else 202f - (5 - stringIndex) * 10f

@Composable
private fun Headstock(
    reading: Reading,
    tuning: Tuning,
    lockedString: Int?,
    onLockString: (Int?) -> Unit,
) {
    BoxWithConstraints(Modifier.widthIn(max = 380.dp).fillMaxWidth()) {
        val unit = maxWidth / DRAWING_WIDTH
        Canvas(Modifier.fillMaxWidth().height(unit * DRAWING_HEIGHT)) {
            val u = size.width / DRAWING_WIDTH
            for (stringIndex in 0..5) {
                val y = pegY(stringIndex) * u
                val knobX = if (stringIndex < 3) 42f else 278f
                drawLine(DustyPink, Offset(knobX * u, y), Offset(postX(stringIndex) * u, y), 10f * u)
            }
            val headstock = Path().apply {
                moveTo(92f * u, 34f * u)
                cubicTo(114.7f * u, 38f * u, 137.3f * u, 31.3f * u, 160f * u, 14f * u)
                cubicTo(182.7f * u, 31.3f * u, 205.3f * u, 38f * u, 228f * u, 34f * u)
                lineTo(222f * u, 250f * u)
                lineTo(98f * u, 250f * u)
                close()
            }
            drawPath(headstock, Brush.horizontalGradient(listOf(WoodMedium, WoodDark), 92f * u, 228f * u))
            drawRect(RosewoodDark, Offset(98f * u, 262f * u), Size(124f * u, 28f * u))
            drawRect(Ivory, Offset(96f * u, 250f * u), Size(128f * u, 12f * u))
            for (stringIndex in 0..5) {
                val color = when (stringIndex) {
                    in reading.tunedStrings -> InTuneGreen
                    reading.stringIndex -> Ivory
                    else -> DustyPink
                }
                val x = (112f + stringIndex * 19.2f) * u
                val post = Offset(postX(stringIndex) * u, pegY(stringIndex) * u)
                val thickness = (3.6f - stringIndex * 0.45f) * u
                drawLine(color, Offset(x, 290f * u), Offset(x, 250f * u), thickness)
                drawLine(color, Offset(x, 250f * u), post, thickness)
                drawCircle(Ivory, 7f * u, post)
            }
        }
        tuning.strings.forEachIndexed { stringIndex, note ->
            TuningPeg(
                note = note,
                stringIndex = stringIndex,
                active = reading.stringIndex == stringIndex,
                locked = lockedString == stringIndex,
                tuned = stringIndex in reading.tunedStrings,
                onClick = { onLockString(if (lockedString == stringIndex) null else stringIndex) },
                modifier = Modifier
                    .offset(
                        x = unit * (if (stringIndex < 3) 42f else 278f) - 29.dp,
                        y = unit * pegY(stringIndex) - 29.dp,
                    )
                    .size(58.dp),
            )
        }
    }
}

@Composable
private fun TuningPeg(
    note: Note,
    stringIndex: Int,
    active: Boolean,
    locked: Boolean,
    tuned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = when {
        tuned -> InTuneGreen
        active || locked -> Spruce
        else -> RosewoodLight
    }
    val textColor = if (tuned || active || locked) RosewoodDark else Ivory
    val description = "${stringNumber(stringIndex)}ª corda, ${note.displayName}" + if (tuned) ", afinada" else ""
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .selectable(selected = locked, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(note.displayName, fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = textColor)
            Text("${stringNumber(stringIndex)}ª", fontSize = 13.sp, lineHeight = 15.sp, color = textColor)
        }
    }
}

@Composable
private fun TuningSelector(tuning: Tuning, onChange: (Tuning) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("Afinação: ${tuning.title}") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Tuning.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.title) },
                    onClick = {
                        expanded = false
                        onChange(option)
                    },
                )
            }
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
