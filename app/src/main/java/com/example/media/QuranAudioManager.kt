package com.example.media

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class PlaybackSource {
    NONE,
    QARI,
    RECORDING,
    QUIZ_AUDIO,
    COMPARE_SIMULTANEOUS,
    COMPARE_ALTERNATE
}

enum class ComparePhase {
    NONE,
    PREPARING,
    QARI_FIRST,
    GAP,
    KID_SECOND,
    SIMULTANEOUS
}

data class AudioPlaybackState(
    val source: PlaybackSource = PlaybackSource.NONE,
    val comparePhase: ComparePhase = ComparePhase.NONE,
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isWaitingBetweenRepeats: Boolean = false,
    val currentSurah: Int = 0,
    val currentAyah: Int = 0,
    val currentRecordingId: Long = -1L,
    val playbackSpeed: Float = 1.0f, // 0.65f, 0.8f, 1.0f, 1.2f
    val repeatTarget: Int = 1, // 1, 3, 5, 7, or 0 for infinite
    val repeatDone: Int = 0,
    val continuousSurahLoop: Boolean = false,
    val repeatPauseEnabled: Boolean = false,
    val surahCycleCount: Int = 1,
    val qariVolume: Float = 0.7f,
    val kidVolume: Float = 1.0f,
    val qariPositionMs: Long = 0L,
    val qariDurationMs: Long = 0L,
    val kidPositionMs: Long = 0L,
    val kidDurationMs: Long = 0L,
    val errorMessage: String? = null
) {
    val qariProgress: Float
        get() = if (qariDurationMs > 0L) (qariPositionMs.toFloat() / qariDurationMs).coerceIn(0f, 1f) else 0f

    val kidProgress: Float
        get() = if (kidDurationMs > 0L) (kidPositionMs.toFloat() / kidDurationMs).coerceIn(0f, 1f) else 0f

    val isComparing: Boolean
        get() = source == PlaybackSource.COMPARE_SIMULTANEOUS || source == PlaybackSource.COMPARE_ALTERNATE
}

class QuranAudioManager {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var companionPlayer: MediaPlayer? = null
    private var pendingRepeatJob: Job? = null
    private var progressTickerJob: Job? = null
    private var lastUrl: String? = null
    private var onAyahCompletedCallback: ((Int, Int, Boolean) -> Unit)? = null
    private var onAdvanceNextCallback: ((Boolean) -> Unit)? = null
    private var autoAdvanceEnabled: Boolean = true

    fun configureCallbacks(
        autoAdvance: Boolean,
        onAyahCompleted: (surah: Int, ayah: Int, isRepeatLoop: Boolean) -> Unit,
        onAdvanceNext: (continuousLoop: Boolean) -> Unit
    ) {
        autoAdvanceEnabled = autoAdvance
        onAyahCompletedCallback = onAyahCompleted
        onAdvanceNextCallback = onAdvanceNext
    }

    fun setRepeatTarget(target: Int) {
        _state.update { it.copy(repeatTarget = target, repeatDone = 0) }
    }

    fun setAutoAdvance(enabled: Boolean) {
        autoAdvanceEnabled = enabled
    }

    fun setContinuousSurahLoop(enabled: Boolean) {
        _state.update {
            it.copy(
                continuousSurahLoop = enabled,
                surahCycleCount = if (enabled) it.surahCycleCount.coerceAtLeast(1) else 1
            )
        }
    }

    fun incrementSurahCycle() {
        _state.update { it.copy(surahCycleCount = it.surahCycleCount + 1) }
    }

    fun resetSurahCycle() {
        _state.update { it.copy(surahCycleCount = 1) }
    }

    fun setRepeatPauseEnabled(enabled: Boolean) {
        _state.update { it.copy(repeatPauseEnabled = enabled) }
    }

    fun setQariVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(qariVolume = clamped) }
        val src = _state.value.source
        if (src == PlaybackSource.COMPARE_SIMULTANEOUS || src == PlaybackSource.COMPARE_ALTERNATE) {
            runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        }
    }

    fun setKidVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(kidVolume = clamped) }
        runCatching { companionPlayer?.setVolume(clamped, clamped) }
        if (_state.value.source == PlaybackSource.RECORDING) {
            runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val mp = mediaPlayer ?: return
        val src = _state.value.source
        if (src == PlaybackSource.QARI ||
            src == PlaybackSource.COMPARE_SIMULTANEOUS ||
            (src == PlaybackSource.COMPARE_ALTERNATE && _state.value.comparePhase == ComparePhase.QARI_FIRST)
        ) {
            applySpeedToPlayer(mp, clamped, startIfNeeded = false)
        }
    }

    private fun applySpeedToPlayer(player: MediaPlayer, speed: Float, startIfNeeded: Boolean) {
        runCatching {
            val wasPlaying = player.isPlaying
            val params = PlaybackParams().setSpeed(speed).setPitch(1.0f)
            player.playbackParams = params
            // On some Android devices setting PlaybackParams auto-starts a paused player
            if (!wasPlaying && !startIfNeeded && player.isPlaying) {
                player.pause()
            } else if (startIfNeeded && !player.isPlaying) {
                player.start()
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun playQariAyah(url: String, surahNumber: Int, ayahNumber: Int, resetRepeat: Boolean = true) {
        cancelPendingRepeat()
        releasePlayerOnly()
        lastUrl = url
        val repeatTarget = _state.value.repeatTarget
        val currentSpeed = _state.value.playbackSpeed
        _state.update {
            it.copy(
                source = PlaybackSource.QARI,
                comparePhase = ComparePhase.NONE,
                isPreparing = true,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentSurah = surahNumber,
                currentAyah = ayahNumber,
                currentRecordingId = -1L,
                qariPositionMs = 0L,
                qariDurationMs = 0L,
                kidPositionMs = 0L,
                kidDurationMs = 0L,
                repeatDone = if (resetRepeat) 0 else it.repeatDone,
                errorMessage = null
            )
        }
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    if (currentSpeed != 1.0f) {
                        applySpeedToPlayer(player, currentSpeed, startIfNeeded = true)
                    } else {
                        player.start()
                    }
                    _state.update { st ->
                        st.copy(
                            isPreparing = false,
                            isPlaying = true,
                            isWaitingBetweenRepeats = false,
                            qariDurationMs = player.duration.toLong().coerceAtLeast(0L)
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    handleQariCompletion(surahNumber, ayahNumber, repeatTarget)
                }
                setOnErrorListener { _, _, _ ->
                    _state.update { st ->
                        st.copy(
                            isPreparing = false,
                            isPlaying = false,
                            isWaitingBetweenRepeats = false,
                            errorMessage = "پخش صوت ناموفق بود. لطفاً اتصال اینترنت را بررسی کن."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    isWaitingBetweenRepeats = false,
                    errorMessage = "پخش صوت نیاز به اینترنت دارد. لطفاً دوباره امتحان کن."
                )
            }
        }
    }

    private fun handleQariCompletion(surahNumber: Int, ayahNumber: Int, repeatTargetSnapshot: Int) {
        val currentState = _state.value
        val currentTarget = currentState.repeatTarget
        val done = currentState.repeatDone + 1
        val isInfiniteAyah = currentTarget == 0
        val shouldRepeatAyah = isInfiniteAyah || done < currentTarget
        val shouldContinue = autoAdvanceEnabled || currentState.continuousSurahLoop
        val delayMs = if (currentState.repeatPauseEnabled) ECHO_PAUSE_MS else 220L

        onAyahCompletedCallback?.invoke(
            surahNumber,
            ayahNumber,
            shouldRepeatAyah || repeatTargetSnapshot > 1 || isInfiniteAyah || currentState.continuousSurahLoop
        )

        if (shouldRepeatAyah) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    repeatDone = done,
                    isWaitingBetweenRepeats = currentState.repeatPauseEnabled
                )
            }
            val url = lastUrl ?: return
            pendingRepeatJob = scope.launch {
                delay(delayMs)
                if (_state.value.source == PlaybackSource.QARI) {
                    playQariAyah(url, surahNumber, ayahNumber, resetRepeat = false)
                }
            }
        } else {
            _state.update {
                it.copy(
                    isPlaying = false,
                    repeatDone = done,
                    isWaitingBetweenRepeats = shouldContinue && currentState.repeatPauseEnabled
                )
            }
            if (shouldContinue) {
                pendingRepeatJob = scope.launch {
                    delay(delayMs)
                    _state.update { st -> st.copy(isWaitingBetweenRepeats = false) }
                    onAdvanceNextCallback?.invoke(_state.value.continuousSurahLoop)
                }
            }
        }
    }

    fun playQuizAudio(source: String, surahNumber: Int, ayahNumber: Int) {
        cancelPendingRepeat()
        releasePlayerOnly()
        _state.update {
            it.copy(
                source = PlaybackSource.QUIZ_AUDIO,
                comparePhase = ComparePhase.NONE,
                isPreparing = true,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentSurah = surahNumber,
                currentAyah = ayahNumber,
                errorMessage = null
            )
        }
        try {
            val speed = _state.value.playbackSpeed
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(source)
                setOnPreparedListener { player ->
                    if (speed != 1.0f) {
                        applySpeedToPlayer(player, speed, startIfNeeded = true)
                    } else {
                        player.start()
                    }
                    _state.update { st -> st.copy(isPreparing = false, isPlaying = true) }
                }
                setOnCompletionListener {
                    _state.update { st -> st.copy(source = PlaybackSource.NONE, isPlaying = false) }
                }
                setOnErrorListener { _, _, _ ->
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            errorMessage = "پخش صوت آزمون نیاز به اینترنت دارد."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "امکان پخش صوت آزمون نیست."
                )
            }
        }
    }

    fun playLocalRecording(recordingId: Long, filePath: String) {
        cancelPendingRepeat()
        releasePlayerOnly()
        val file = File(filePath)
        if (!file.exists()) {
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    isPlaying = false,
                    isWaitingBetweenRepeats = false,
                    errorMessage = "فایل صدای ضبط‌شده پیدا نشد."
                )
            }
            return
        }
        val kidVol = _state.value.kidVolume
        _state.update {
            it.copy(
                source = PlaybackSource.RECORDING,
                comparePhase = ComparePhase.NONE,
                isPreparing = true,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentRecordingId = recordingId,
                qariPositionMs = 0L,
                qariDurationMs = 0L,
                kidPositionMs = 0L,
                kidDurationMs = 0L,
                errorMessage = null
            )
        }
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(filePath)
                setVolume(kidVol, kidVol)
                setOnPreparedListener { player ->
                    player.start()
                    _state.update { st ->
                        st.copy(
                            isPreparing = false,
                            isPlaying = true,
                            kidDurationMs = player.duration.toLong().coerceAtLeast(0L)
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    stopProgressTicker()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            kidPositionMs = st.kidDurationMs
                        )
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopProgressTicker()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            errorMessage = "خطا در پخش صدای ضبط‌شده."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "امکان پخش این فایل صوتی نیست."
                )
            }
        }
    }

    /**
     * Synchronized dual-track playback: starts the Qari Tarteel track and the child's
     * recording at the exact same moment once both MediaPlayers finish preparing.
     */
    fun playSimultaneousComparison(
        recordingId: Long,
        qariSource: String,
        kidFilePath: String,
        surahNumber: Int,
        ayahNumber: Int
    ) {
        cancelPendingRepeat()
        releasePlayerOnly()
        val file = File(kidFilePath)
        if (!file.exists()) {
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    errorMessage = "فایل صدای ضبط‌شده پیدا نشد."
                )
            }
            return
        }

        val currentSpeed = _state.value.playbackSpeed
        val qariVol = _state.value.qariVolume
        val kidVol = _state.value.kidVolume

        _state.update {
            it.copy(
                source = PlaybackSource.COMPARE_SIMULTANEOUS,
                comparePhase = ComparePhase.PREPARING,
                isPreparing = true,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentSurah = surahNumber,
                currentAyah = ayahNumber,
                currentRecordingId = recordingId,
                qariPositionMs = 0L,
                qariDurationMs = 0L,
                kidPositionMs = 0L,
                kidDurationMs = 0L,
                errorMessage = null
            )
        }

        var qariReady = false
        var kidReady = false
        var qariDone = false
        var kidDone = false
        var started = false

        val tryStartBoth: () -> Unit = {
            if (!started && qariReady && kidReady && _state.value.source == PlaybackSource.COMPARE_SIMULTANEOUS) {
                started = true
                val qMp = mediaPlayer
                val kMp = companionPlayer
                val qDur = runCatching { qMp?.duration?.toLong()?.coerceAtLeast(0L) ?: 0L }.getOrDefault(0L)
                val kDur = runCatching { kMp?.duration?.toLong()?.coerceAtLeast(0L) ?: 0L }.getOrDefault(0L)
                runCatching {
                    qMp?.setVolume(qariVol, qariVol)
                    if (currentSpeed != 1.0f && qMp != null) {
                        applySpeedToPlayer(qMp, currentSpeed, startIfNeeded = true)
                    } else {
                        qMp?.start()
                    }
                    kMp?.setVolume(kidVol, kidVol)
                    kMp?.start()
                }
                _state.update { st ->
                    st.copy(
                        comparePhase = ComparePhase.SIMULTANEOUS,
                        isPreparing = false,
                        isPlaying = true,
                        qariDurationMs = qDur,
                        kidDurationMs = kDur
                    )
                }
                startProgressTicker()
            }
        }

        val checkBothDone: () -> Unit = {
            if (qariDone && kidDone && _state.value.source == PlaybackSource.COMPARE_SIMULTANEOUS) {
                stopProgressTicker()
                _state.update { st ->
                    st.copy(
                        source = PlaybackSource.NONE,
                        comparePhase = ComparePhase.NONE,
                        isPlaying = false,
                        currentRecordingId = -1L,
                        qariPositionMs = st.qariDurationMs,
                        kidPositionMs = st.kidDurationMs
                    )
                }
                releasePlayerOnly()
            }
        }

        try {
            val qPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(qariSource)
                setVolume(qariVol, qariVol)
                setOnPreparedListener {
                    qariReady = true
                    tryStartBoth()
                }
                setOnCompletionListener {
                    qariDone = true
                    _state.update { st -> st.copy(qariPositionMs = st.qariDurationMs) }
                    checkBothDone()
                }
                setOnErrorListener { _, _, _ ->
                    releasePlayerOnly()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            errorMessage = "برای پخش همزمان، صوت قاری را دانلود کن یا اینترنت را وصل کن."
                        )
                    }
                    true
                }
                prepareAsync()
            }

            val kPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(kidFilePath)
                setVolume(kidVol, kidVol)
                setOnPreparedListener {
                    kidReady = true
                    tryStartBoth()
                }
                setOnCompletionListener {
                    kidDone = true
                    _state.update { st -> st.copy(kidPositionMs = st.kidDurationMs) }
                    checkBothDone()
                }
                setOnErrorListener { _, _, _ ->
                    releasePlayerOnly()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            errorMessage = "خطا در پخش صدای ضبط‌شده."
                        )
                    }
                    true
                }
                prepareAsync()
            }

            mediaPlayer = qPlayer
            companionPlayer = kPlayer
        } catch (_: Exception) {
            releasePlayerOnly()
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    isPreparing = false,
                    isPlaying = false,
                    currentRecordingId = -1L,
                    errorMessage = "امکان پخش همزمان نیست. اینترنت یا فایل صوتی را بررسی کن."
                )
            }
        }
    }

    /**
     * Sequential comparison: plays the Qari's Tarteel ayah first, pauses briefly,
     * then automatically plays the child's recording so differences are crystal clear.
     */
    fun playSequentialComparison(
        recordingId: Long,
        qariSource: String,
        kidFilePath: String,
        surahNumber: Int,
        ayahNumber: Int
    ) {
        cancelPendingRepeat()
        releasePlayerOnly()
        val file = File(kidFilePath)
        if (!file.exists()) {
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    errorMessage = "فایل صدای ضبط‌شده پیدا نشد."
                )
            }
            return
        }

        val currentSpeed = _state.value.playbackSpeed
        val qariVol = _state.value.qariVolume
        val kidVol = _state.value.kidVolume

        _state.update {
            it.copy(
                source = PlaybackSource.COMPARE_ALTERNATE,
                comparePhase = ComparePhase.PREPARING,
                isPreparing = true,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentSurah = surahNumber,
                currentAyah = ayahNumber,
                currentRecordingId = recordingId,
                qariPositionMs = 0L,
                qariDurationMs = 0L,
                kidPositionMs = 0L,
                kidDurationMs = 0L,
                errorMessage = null
            )
        }

        try {
            val qPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(qariSource)
                setVolume(qariVol, qariVol)
                setOnPreparedListener { player ->
                    val qDur = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                    if (currentSpeed != 1.0f) {
                        applySpeedToPlayer(player, currentSpeed, startIfNeeded = true)
                    } else {
                        player.start()
                    }
                    _state.update { st ->
                        st.copy(
                            comparePhase = ComparePhase.QARI_FIRST,
                            isPreparing = false,
                            isPlaying = true,
                            qariDurationMs = qDur
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    stopProgressTicker()
                    _state.update { st ->
                        st.copy(
                            comparePhase = ComparePhase.GAP,
                            isPlaying = false,
                            qariPositionMs = st.qariDurationMs
                        )
                    }
                    pendingRepeatJob = scope.launch {
                        delay(COMPARE_GAP_MS)
                        if (_state.value.source == PlaybackSource.COMPARE_ALTERNATE) {
                            startKidPhaseForSequential(kidFilePath, kidVol)
                        }
                    }
                }
                setOnErrorListener { _, _, _ ->
                    releasePlayerOnly()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            errorMessage = "برای مقایسه با قاری، صوت این آیه را دانلود کن یا اینترنت را وصل کن."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = qPlayer
        } catch (_: Exception) {
            releasePlayerOnly()
            _state.update {
                it.copy(
                    source = PlaybackSource.NONE,
                    comparePhase = ComparePhase.NONE,
                    isPreparing = false,
                    isPlaying = false,
                    currentRecordingId = -1L,
                    errorMessage = "امکان شروع مقایسه نیست. اینترنت یا فایل صوتی را بررسی کن."
                )
            }
        }
    }

    private fun startKidPhaseForSequential(kidFilePath: String, kidVol: Float) {
        releasePlayerOnly()
        try {
            val kPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(kidFilePath)
                setVolume(kidVol, kidVol)
                setOnPreparedListener { player ->
                    val kDur = runCatching { player.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                    player.start()
                    _state.update { st ->
                        st.copy(
                            comparePhase = ComparePhase.KID_SECOND,
                            isPreparing = false,
                            isPlaying = true,
                            kidDurationMs = kDur
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    stopProgressTicker()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            kidPositionMs = st.kidDurationMs
                        )
                    }
                    releasePlayerOnly()
                }
                setOnErrorListener { _, _, _ ->
                    releasePlayerOnly()
                    _state.update { st ->
                        st.copy(
                            source = PlaybackSource.NONE,
                            comparePhase = ComparePhase.NONE,
                            isPreparing = false,
                            isPlaying = false,
                            currentRecordingId = -1L,
                            errorMessage = "خطا در پخش صدای ضبط‌شده."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            companionPlayer = kPlayer
        } catch (_: Exception) {
            stop()
        }
    }

    private fun startProgressTicker() {
        stopProgressTicker()
        progressTickerJob = scope.launch {
            while (true) {
                val st = _state.value
                when (st.source) {
                    PlaybackSource.COMPARE_SIMULTANEOUS -> {
                        val qPos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: st.qariPositionMs }.getOrDefault(st.qariPositionMs)
                        val kPos = runCatching { companionPlayer?.currentPosition?.toLong() ?: st.kidPositionMs }.getOrDefault(st.kidPositionMs)
                        _state.update { cur ->
                            cur.copy(
                                qariPositionMs = qPos.coerceAtMost(cur.qariDurationMs.coerceAtLeast(qPos)),
                                kidPositionMs = kPos.coerceAtMost(cur.kidDurationMs.coerceAtLeast(kPos))
                            )
                        }
                    }
                    PlaybackSource.COMPARE_ALTERNATE -> {
                        if (st.comparePhase == ComparePhase.QARI_FIRST) {
                            val qPos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: st.qariPositionMs }.getOrDefault(st.qariPositionMs)
                            _state.update { cur -> cur.copy(qariPositionMs = qPos) }
                        } else if (st.comparePhase == ComparePhase.KID_SECOND) {
                            val kPos = runCatching { companionPlayer?.currentPosition?.toLong() ?: st.kidPositionMs }.getOrDefault(st.kidPositionMs)
                            _state.update { cur -> cur.copy(kidPositionMs = kPos) }
                        }
                    }
                    PlaybackSource.QARI -> {
                        val qPos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
                        _state.update { cur -> cur.copy(qariPositionMs = qPos) }
                    }
                    PlaybackSource.RECORDING -> {
                        val kPos = runCatching { mediaPlayer?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
                        _state.update { cur -> cur.copy(kidPositionMs = kPos) }
                    }
                    else -> break
                }
                delay(80L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = null
    }

    fun pauseOrResume() {
        cancelPendingRepeat()
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                companionPlayer?.takeIf { it.isPlaying }?.pause()
                _state.update { it.copy(isPlaying = false, isWaitingBetweenRepeats = false) }
            } else {
                val speed = _state.value.playbackSpeed
                if (speed != 1.0f &&
                    (_state.value.source == PlaybackSource.QARI || _state.value.source == PlaybackSource.COMPARE_SIMULTANEOUS)
                ) {
                    applySpeedToPlayer(mp, speed, startIfNeeded = true)
                } else {
                    mp.start()
                }
                if (_state.value.source == PlaybackSource.COMPARE_SIMULTANEOUS) {
                    companionPlayer?.start()
                }
                _state.update { it.copy(isPlaying = true, isWaitingBetweenRepeats = false) }
            }
        }
    }

    fun stop() {
        cancelPendingRepeat()
        stopProgressTicker()
        releasePlayerOnly()
        _state.update {
            it.copy(
                source = PlaybackSource.NONE,
                comparePhase = ComparePhase.NONE,
                isPreparing = false,
                isPlaying = false,
                isWaitingBetweenRepeats = false,
                currentRecordingId = -1L,
                qariPositionMs = 0L,
                qariDurationMs = 0L,
                kidPositionMs = 0L,
                kidDurationMs = 0L,
                repeatDone = 0,
                surahCycleCount = 1
            )
        }
    }

    private fun cancelPendingRepeat() {
        pendingRepeatJob?.cancel()
        pendingRepeatJob = null
    }

    private fun releasePlayerOnly() {
        stopProgressTicker()
        runCatching {
            mediaPlayer?.setOnPreparedListener(null)
            mediaPlayer?.setOnCompletionListener(null)
            mediaPlayer?.setOnErrorListener(null)
            mediaPlayer?.stop()
        }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null

        runCatching {
            companionPlayer?.setOnPreparedListener(null)
            companionPlayer?.setOnCompletionListener(null)
            companionPlayer?.setOnErrorListener(null)
            companionPlayer?.stop()
        }
        runCatching { companionPlayer?.release() }
        companionPlayer = null
    }

    fun release() {
        stop()
    }

    companion object {
        const val ECHO_PAUSE_MS = 1500L
        const val COMPARE_GAP_MS = 700L
        val SPEED_PRESETS = listOf(0.65f, 0.8f, 1.0f, 1.2f)
    }
}
