package io.github.robsonrjunior.afinador.tuning

import kotlin.math.log2
import kotlin.math.pow

private val NAMES = listOf("Dó", "Dó♯", "Ré", "Ré♯", "Mi", "Fá", "Fá♯", "Sol", "Sol♯", "Lá", "Lá♯", "Si")

@JvmInline
value class Note(val midi: Int) {
    val displayName: String get() = NAMES[midi.mod(12)]
    val frequency: Double get() = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun centsFrom(hz: Double): Double = 1200 * log2(hz / frequency)
}

enum class Tuning(val title: String, midis: List<Int>) {
    STANDARD("Padrão", listOf(40, 45, 50, 55, 59, 64)),
    HALF_STEP_DOWN("Meio tom abaixo", listOf(39, 44, 49, 54, 58, 63)),
    WHOLE_STEP_DOWN("Um tom abaixo", listOf(38, 43, 48, 53, 57, 62)),
    DROP_D("Ré grave (Drop D)", listOf(38, 45, 50, 55, 59, 64));

    val strings: List<Note> = midis.map(::Note)
}

fun stringNumber(index: Int): Int = 6 - index
