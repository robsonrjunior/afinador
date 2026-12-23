package io.github.robsonrjunior.afinador

import io.github.robsonrjunior.afinador.audio.PitchDetector
import io.github.robsonrjunior.afinador.tuning.Note
import io.github.robsonrjunior.afinador.tuning.Tuning
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PitchDetectorTest {
    private val sampleRate = 44_100
    private val detector = PitchDetector(sampleRate)

    private fun pluckedString(hz: Double, gain: Double = 0.2, weakBass: Boolean = false): FloatArray {
        val random = Random(1)
        return FloatArray(PitchDetector.BLOCK_SIZE) { i ->
            val t = 0.15 + i / sampleRate.toDouble()
            var v = 0.0
            for (k in 1..12) {
                val weight = abs(sin(k * PI * 0.18)) / k.toDouble().pow(1.1) * if (weakBass && k == 1) 0.15 else 1.0
                v += weight * exp(-t * (0.6 + 0.25 * k)) * sin(2 * PI * hz * k * t + k)
            }
            (gain * v + random.nextDouble(-0.002, 0.002)).toFloat()
        }
    }

    private fun assertDetects(hz: Double, weakBass: Boolean = false) {
        val measured = detector.detect(pluckedString(hz, weakBass = weakBass))
        assertNotNull("Nada detectado em $hz Hz", measured)
        val error = 1200 * kotlin.math.log2(measured!! / hz)
        assertTrue("Erro de $error cents em $hz Hz", abs(error) < 2)
    }

    @Test
    fun detectsAllStringsInAndOutOfTune() {
        for (tuning in Tuning.entries) for (note in tuning.strings) for (cents in listOf(-60, -20, 0, 20, 60)) {
            assertDetects(note.frequency * 2.0.pow(cents / 1200.0))
        }
    }

    @Test
    fun detectsLowStringsWhenMicrophoneCutsBass() {
        assertDetects(Note(40).frequency, weakBass = true)
        assertDetects(Note(45).frequency, weakBass = true)
    }

    @Test
    fun ignoresSilenceAndNoise() {
        val random = Random(2)
        assertNull(detector.detect(FloatArray(4096)))
        assertNull(detector.detect(FloatArray(4096) { random.nextDouble(-0.1, 0.1).toFloat() }))
    }
}
