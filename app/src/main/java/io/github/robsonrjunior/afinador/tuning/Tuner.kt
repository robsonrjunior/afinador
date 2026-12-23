package io.github.robsonrjunior.afinador.tuning

import kotlin.math.abs

data class Reading(
    val stringIndex: Int? = null,
    val hz: Double? = null,
    val cents: Double? = null,
    val tunedStrings: Set<Int> = emptySet(),
) {
    val inTune: Boolean get() = cents != null && abs(cents) <= TOLERANCE_CENTS
}

const val TOLERANCE_CENTS = 5.0

class Tuner(private var tuning: Tuning = Tuning.STANDARD, private var lockedString: Int? = null) {
    private val recent = ArrayDeque<Double>()
    private var silentCount = 0
    private var inTuneCount = 0

    var reading = Reading(stringIndex = lockedString)
        private set

    fun changeTuning(newTuning: Tuning) {
        tuning = newTuning
        reset()
        reading = Reading(stringIndex = lockedString)
    }

    fun lockString(stringIndex: Int?) {
        lockedString = stringIndex
        reset()
        reading = Reading(stringIndex = stringIndex, tunedStrings = reading.tunedStrings)
    }

    fun process(hz: Double?): Reading {
        if (hz == null) {
            if (++silentCount > 8) reset()
            return reading
        }
        silentCount = 0
        if (recent.isNotEmpty() && abs(Note(69).centsFrom(hz) - Note(69).centsFrom(recent.last())) > 80) {
            recent.clear()
            inTuneCount = 0
        }
        recent.addLast(hz)
        if (recent.size > 5) recent.removeFirst()
        if (recent.size < 3) return reading

        val median = recent.sorted()[recent.size / 2]
        val strings = tuning.strings
        val stringIndex = lockedString ?: strings.indices.minBy { abs(strings[it].centsFrom(median)) }
        val cents = strings[stringIndex].centsFrom(median)

        if (stringIndex != reading.stringIndex) inTuneCount = 0
        inTuneCount = if (abs(cents) <= TOLERANCE_CENTS) inTuneCount + 1 else 0
        val tunedStrings = when {
            inTuneCount >= 6 -> reading.tunedStrings + stringIndex
            abs(cents) > 12 -> reading.tunedStrings - stringIndex
            else -> reading.tunedStrings
        }
        reading = Reading(stringIndex, median, cents, tunedStrings)
        return reading
    }

    private fun reset() {
        recent.clear()
        silentCount = 0
        inTuneCount = 0
    }
}
