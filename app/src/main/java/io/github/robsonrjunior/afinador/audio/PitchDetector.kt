package io.github.robsonrjunior.afinador.audio

import kotlin.math.ceil
import kotlin.math.sqrt

class PitchDetector(private val sampleRate: Int) {
    private val minLag = (sampleRate / MAX_FREQUENCY).toInt()
    private val maxLag = ceil(sampleRate / MIN_FREQUENCY).toInt()
    private val difference = FloatArray(maxLag + 2)

    init {
        require(WINDOW + maxLag + 1 < BLOCK_SIZE) { "Taxa de amostragem alta demais: $sampleRate" }
    }

    fun detect(samples: FloatArray): Double? {
        require(samples.size >= BLOCK_SIZE)
        if (rms(samples) < MIN_RMS) return null

        var sum = 0f
        for (lag in 1..maxLag + 1) {
            var total = 0f
            for (i in 0 until WINDOW) {
                val d = samples[i] - samples[i + lag]
                total += d * d
            }
            sum += total
            difference[lag] = if (sum > 0f) total * lag / sum else 1f
        }

        var lag = minLag
        while (lag <= maxLag && difference[lag] >= THRESHOLD) lag++
        while (lag < maxLag && difference[lag + 1] < difference[lag]) lag++
        if (lag >= maxLag) return null

        val before = difference[lag - 1]
        val center = difference[lag]
        val after = difference[lag + 1]
        val curvature = before - 2 * center + after
        val shift = if (curvature != 0f) (before - after) / (2 * curvature) else 0f
        return sampleRate / (lag + shift).toDouble()
    }

    private fun rms(samples: FloatArray): Float {
        var sum = 0f
        for (v in samples) sum += v * v
        return sqrt(sum / samples.size)
    }

    companion object {
        const val BLOCK_SIZE = 4096
        private const val WINDOW = 2048
        private const val MIN_FREQUENCY = 60.0
        private const val MAX_FREQUENCY = 450.0
        private const val THRESHOLD = 0.15f
        private const val MIN_RMS = 0.0025f
    }
}
