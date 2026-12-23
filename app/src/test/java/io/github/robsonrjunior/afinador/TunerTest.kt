package io.github.robsonrjunior.afinador

import io.github.robsonrjunior.afinador.tuning.Note
import io.github.robsonrjunior.afinador.tuning.Reading
import io.github.robsonrjunior.afinador.tuning.Tuner
import io.github.robsonrjunior.afinador.tuning.Tuning
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TunerTest {
    private fun Note.detunedBy(cents: Double) = frequency * 2.0.pow(cents / 1200)
    private fun Tuner.play(hz: Double, times: Int = 10): Reading {
        repeat(times) { process(hz) }
        return reading
    }

    @Test
    fun recognizesEachStringAutomatically() {
        val tuner = Tuner()
        Tuning.STANDARD.strings.forEachIndexed { i, note ->
            val reading = tuner.play(note.detunedBy(-30.0))
            assertEquals(i, reading.stringIndex)
            assertEquals(-30.0, reading.cents!!, 0.01)
            assertFalse(reading.inTune)
        }
    }

    @Test
    fun marksAndUnmarksTunedStrings() {
        val tuner = Tuner()
        val aString = Tuning.STANDARD.strings[1]
        assertTrue(1 in tuner.play(aString.detunedBy(2.0)).tunedStrings)
        assertFalse(1 in tuner.play(aString.detunedBy(30.0)).tunedStrings)
    }

    @Test
    fun lockedStringDoesNotJump() {
        val tuner = Tuner()
        tuner.lockString(0)
        val reading = tuner.play(Tuning.STANDARD.strings[1].frequency)
        assertEquals(0, reading.stringIndex)
        assertEquals(500.0, reading.cents!!, 0.01)
    }

    @Test
    fun singleOutlierDoesNotMoveReading() {
        val tuner = Tuner()
        val gFrequency = Tuning.STANDARD.strings[3].frequency
        tuner.play(gFrequency)
        assertEquals(gFrequency, tuner.process(gFrequency * 2).hz!!, 0.01)
    }

    @Test
    fun changingTuningStartsOver() {
        val tuner = Tuner()
        tuner.play(Tuning.STANDARD.strings[0].frequency)
        tuner.changeTuning(Tuning.DROP_D)
        assertTrue(tuner.reading.tunedStrings.isEmpty())
        assertEquals("Ré", Tuning.DROP_D.strings[0].displayName)
    }
}
