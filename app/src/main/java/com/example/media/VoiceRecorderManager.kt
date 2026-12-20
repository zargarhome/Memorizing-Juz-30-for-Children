package com.example.media

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val amplitude: Float = 0f,
    val errorMessage: String? = null
)

data class CompletedRecording(
    val filePath: String,
    val durationMs: Long
)

class VoiceRecorderManager(private val context: Context) {

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMs: Long = 0L
    private var meterJob: Job? = null

    fun startRecording(surahNumber: Int, ayahNumber: Int, scope: CoroutineScope): Boolean {
        if (_state.value.isRecording) return false
        return try {
            val dir = File(context.filesDir, "recordings").apply { mkdirs() }
            val outFile = File(dir, "surah_${surahNumber}_ayah_${ayahNumber}_${System.currentTimeMillis()}.m4a")
            currentFile = outFile

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96000)
                setAudioSamplingRate(44100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            startTimeMs = System.currentTimeMillis()
            _state.value = RecordingState(isRecording = true, elapsedMs = 0L, amplitude = 0f)

            meterJob?.cancel()
            meterJob = scope.launch(Dispatchers.Main) {
                while (isActive && _state.value.isRecording) {
                    val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                    val normalized = (amp / 20000f).coerceIn(0.08f, 1f)
                    val elapsed = System.currentTimeMillis() - startTimeMs
                    _state.update { it.copy(elapsedMs = elapsed, amplitude = normalized) }
                    delay(70L)
                }
            }
            true
        } catch (_: Exception) {
            cleanupRecorder()
            _state.value = RecordingState(
                isRecording = false,
                errorMessage = "ضبط صدا در دسترس نیست. لطفاً اجازه میکروفون را بررسی کن."
            )
            false
        }
    }

    fun stopRecording(): CompletedRecording? {
        meterJob?.cancel()
        meterJob = null
        val file = currentFile
        val elapsed = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(500L)
        var saved = false
        try {
            recorder?.stop()
            saved = file != null && file.exists() && file.length() > 0L
        } catch (_: Exception) {
            runCatching { file?.delete() }
        } finally {
            cleanupRecorder()
            _state.value = RecordingState(isRecording = false, elapsedMs = 0L, amplitude = 0f)
        }
        return if (saved && file != null) CompletedRecording(file.absolutePath, elapsed) else null
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun cleanupRecorder() {
        runCatching { recorder?.reset() }
        runCatching { recorder?.release() }
        recorder = null
        currentFile = null
    }

    fun release() {
        meterJob?.cancel()
        cleanupRecorder()
    }
}
