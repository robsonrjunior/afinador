package io.github.robsonrjunior.afinador.audio

import android.Manifest
import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

private const val SAMPLE_RATE = 44_100

@RequiresPermission(Manifest.permission.RECORD_AUDIO)
fun listenToFrequencies(context: Context): Flow<Double?> = flow {
    val encoding = AudioFormat.ENCODING_PCM_16BIT
    val channel = AudioFormat.CHANNEL_IN_MONO
    val minBufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, channel, encoding)
    if (minBufferSize <= 0) throw IOException("Formato de áudio não suportado")

    val block = FloatArray(PitchDetector.BLOCK_SIZE)
    val chunk = ShortArray(block.size / 2)
    val recorder = AudioRecord(audioSource(context), SAMPLE_RATE, channel, encoding, maxOf(minBufferSize, block.size * 4))
    try {
        if (recorder.state != AudioRecord.STATE_INITIALIZED) throw IOException("Microfone indisponível")
        recorder.startRecording()
        if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) throw IOException("Microfone em uso")

        val detector = PitchDetector(SAMPLE_RATE)
        while (true) {
            currentCoroutineContext().ensureActive()
            val readCount = recorder.read(chunk, 0, chunk.size)
            if (readCount < 0) throw IOException("Falha ao ler o microfone: $readCount")
            if (readCount == 0) continue

            block.copyInto(block, 0, readCount, block.size)
            for (i in 0 until readCount) block[block.size - readCount + i] = chunk[i] / 32768f
            emit(detector.detect(block))
        }
    } finally {
        recorder.release()
    }
}.flowOn(Dispatchers.IO)

private fun audioSource(context: Context): Int {
    val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    val supportsUnprocessed = audio.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED)
    return if (supportsUnprocessed == "true") MediaRecorder.AudioSource.UNPROCESSED
    else MediaRecorder.AudioSource.VOICE_RECOGNITION
}
