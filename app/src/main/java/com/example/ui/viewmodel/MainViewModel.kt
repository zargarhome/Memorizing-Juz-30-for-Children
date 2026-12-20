package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.Juz30SeedData
import com.example.data.local.KidProfileEntity
import com.example.data.local.QuizResultEntity
import com.example.data.local.RecordingEntity
import com.example.data.local.UserStatsEntity
import com.example.data.model.AyahItem
import com.example.data.model.BadgeInfo
import com.example.data.model.QuizMode
import com.example.data.model.QuizQuestion
import com.example.data.model.SurahDownloadState
import com.example.data.model.SurahMeta
import com.example.data.model.SurahWithProgress
import com.example.data.remote.AlQuranApiService
import com.example.data.repository.QuranRepository
import com.example.media.AudioCacheManager
import com.example.media.AudioPlaybackState
import com.example.media.PlaybackSource
import com.example.media.QuranAudioManager
import com.example.media.RecordingState
import com.example.media.VoiceRecorderManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SurahLoadState {
    data object Loading : SurahLoadState
    data class Success(val ayahs: List<AyahItem>) : SurahLoadState
    data class Error(val message: String) : SurahLoadState
}

data class ActiveSurahUiState(
    val surahMeta: SurahMeta = Juz30SeedData.getSurahMeta(114),
    val loadState: SurahLoadState = SurahLoadState.Loading,
    val selectedAyahIndex: Int = 0,
    val isFlashcardMode: Boolean = true,
    val isArabicHiddenForTest: Boolean = false,
    val autoAdvance: Boolean = true,
    val rangeStartAyah: Int? = null,
    val rangeEndAyah: Int? = null,
    val showCelebrationDialog: Boolean = false,
    val statusBanner: String? = null
)

data class QuizUiState(
    val selectedMode: QuizMode = QuizMode.GUESS_SURAH,
    val isPlayingQuiz: Boolean = false,
    val isFinished: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val selectedOrderIndices: List<Int> = emptyList(),
    val isAnswerRevealed: Boolean = false,
    val isLastOrderCorrect: Boolean = false,
    val score: Int = 0,
    val comboStreak: Int = 0,
    val bestCombo: Int = 0,
    val lastStarsEarned: Int = 0,
    val focusSurahNumber: Int? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository = QuranRepository(
        dao = database.quranDao(),
        api = AlQuranApiService.create()
    )
    private val audioManager = QuranAudioManager()
    private val audioCacheManager = AudioCacheManager(application.applicationContext)
    private val recorderManager = VoiceRecorderManager(application.applicationContext)

    val surahsWithProgress: StateFlow<List<SurahWithProgress>> =
        repository.allSurahsWithProgress.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Juz30SeedData.surahs.map {
                SurahWithProgress(it, false, 0, 0, 0, 0L)
            }
        )

    val userStats: StateFlow<UserStatsEntity> =
        repository.userStats.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserStatsEntity()
        )

    val allProfiles: StateFlow<List<KidProfileEntity>> =
        repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activeProfile: StateFlow<KidProfileEntity> =
        repository.activeProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = KidProfileEntity(id = 1L, name = "قهرمان قرآن")
        )

    val favoriteAyahs: StateFlow<List<FavoriteAyahEntity>> =
        repository.favoriteAyahs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalStars: StateFlow<Int> =
        repository.totalStars.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val badges: StateFlow<List<BadgeInfo>> =
        repository.badges.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allRecordings: StateFlow<List<RecordingEntity>> =
        repository.recordings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val quizResults: StateFlow<List<QuizResultEntity>> =
        repository.quizResults.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state
    val recordingState: StateFlow<RecordingState> = recorderManager.state
    val downloadStates: StateFlow<Map<String, SurahDownloadState>> = audioCacheManager.downloadStates

    private val _activeSurahState = MutableStateFlow(ActiveSurahUiState())
    val activeSurahState: StateFlow<ActiveSurahUiState> = _activeSurahState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            userStats.collect { stats ->
                audioManager.setPlaybackSpeed(stats.playbackSpeed)
                audioManager.setRepeatPauseEnabled(stats.repeatPauseEnabled)
                refreshAllShortSurahDownloadStates(stats.selectedReciterId)
            }
        }
        audioManager.configureCallbacks(
            autoAdvance = true,
            onAyahCompleted = { surah, ayah, isRepeatLoop ->
                viewModelScope.launch {
                    repository.markAyahPracticed(surah, ayah, isRepeatCompletion = isRepeatLoop)
                }
            },
            onAdvanceNext = { continuousLoop ->
                advanceToNextAyahAndPlay(continuousLoop)
            }
        )
    }

    private fun refreshAllShortSurahDownloadStates(reciterId: String) {
        val folder = Juz30SeedData.getReciter(reciterId).everyAyahFolder
        Juz30SeedData.surahs.forEach { meta ->
            audioCacheManager.refreshSurahStatus(folder, meta.number, meta.ayahCount)
        }
    }

    fun getDownloadStateForSurah(surahNumber: Int): SurahDownloadState {
        val folder = Juz30SeedData.getReciter(userStats.value.selectedReciterId).everyAyahFolder
        return downloadStates.value["$folder:$surahNumber"] ?: SurahDownloadState(
            totalCount = Juz30SeedData.getSurahMeta(surahNumber).ayahCount
        )
    }

    fun downloadActiveSurahAudio() {
        val meta = _activeSurahState.value.surahMeta
        val folder = Juz30SeedData.getReciter(userStats.value.selectedReciterId).everyAyahFolder
        viewModelScope.launch {
            val result = audioCacheManager.downloadSurahAudio(folder, meta.number, meta.ayahCount)
            result.onSuccess {
                _activeSurahState.update {
                    it.copy(statusBanner = "صوت سوره ${meta.persianName} ذخیره شد! حالا بدون اینترنت هم پخش می‌شود.")
                }
            }
        }
    }

    fun deleteActiveSurahAudio() {
        val meta = _activeSurahState.value.surahMeta
        val folder = Juz30SeedData.getReciter(userStats.value.selectedReciterId).everyAyahFolder
        viewModelScope.launch {
            audioCacheManager.deleteSurahAudio(folder, meta.number, meta.ayahCount)
            _activeSurahState.update {
                it.copy(statusBanner = "فایل صوتی ذخیره‌شده حذف شد.")
            }
        }
    }

    fun openSurah(surahNumber: Int, startAyahNumber: Int? = null) {
        val meta = Juz30SeedData.getSurahMeta(surahNumber)
        audioManager.stop()
        if (recorderManager.state.value.isRecording) {
            recorderManager.stopRecording()
        }
        val folder = Juz30SeedData.getReciter(userStats.value.selectedReciterId).everyAyahFolder
        audioCacheManager.refreshSurahStatus(folder, meta.number, meta.ayahCount)

        _activeSurahState.value = ActiveSurahUiState(
            surahMeta = meta,
            loadState = SurahLoadState.Loading,
            selectedAyahIndex = 0,
            isFlashcardMode = _activeSurahState.value.isFlashcardMode,
            autoAdvance = _activeSurahState.value.autoAdvance
        )
        viewModelScope.launch {
            repository.setLastSurah(surahNumber)
            val result = repository.loadSurahAyahs(surahNumber)
            result.fold(
                onSuccess = { ayahs ->
                    val targetIdx = if (startAyahNumber != null) {
                        ayahs.indexOfFirst { it.ayahNumber == startAyahNumber }.coerceAtLeast(0)
                    } else 0
                    _activeSurahState.update {
                        it.copy(
                            loadState = SurahLoadState.Success(ayahs),
                            selectedAyahIndex = targetIdx
                        )
                    }
                },
                onFailure = {
                    _activeSurahState.update {
                        it.copy(
                            loadState = SurahLoadState.Error(
                                "برای دریافت متن کامل سوره ${meta.persianName} نیاز به اتصال اینترنت است. بعد از یک بار دریافت، بدون اینترنت هم همیشه در دسترس خواهد بود!"
                            )
                        )
                    }
                }
            )
        }
    }

    fun retryLoadActiveSurah() {
        openSurah(_activeSurahState.value.surahMeta.number)
    }

    fun selectAyah(index: Int, autoPlay: Boolean = false) {
        val ayahs = (_activeSurahState.value.loadState as? SurahLoadState.Success)?.ayahs ?: return
        val safeIdx = index.coerceIn(0, (ayahs.size - 1).coerceAtLeast(0))
        _activeSurahState.update {
            it.copy(selectedAyahIndex = safeIdx, isArabicHiddenForTest = false)
        }
        if (autoPlay && ayahs.isNotEmpty()) {
            playAyah(ayahs[safeIdx])
        }
    }

    fun playOrPauseCurrentAyah() {
        val state = _activeSurahState.value
        val ayahs = (state.loadState as? SurahLoadState.Success)?.ayahs ?: return
        if (ayahs.isEmpty()) return
        val currentAyah = ayahs.getOrElse(state.selectedAyahIndex) { ayahs.first() }
        val audio = audioManager.state.value

        if (audio.currentSurah == currentAyah.surahNumber &&
            audio.currentAyah == currentAyah.ayahNumber &&
            audio.source == PlaybackSource.QARI &&
            !audio.isPreparing &&
            audio.errorMessage == null
        ) {
            if (audio.isPlaying) {
                audioManager.pauseOrResume()
            } else {
                playAyah(currentAyah)
            }
        } else {
            playAyah(currentAyah)
        }
    }

    fun playAyah(ayah: AyahItem) {
        if (recorderManager.state.value.isRecording) {
            recorderManager.stopRecording()
        }
        val reciter = Juz30SeedData.getReciter(userStats.value.selectedReciterId)
        val playableSource = audioCacheManager.getPlayableSource(
            reciterFolder = reciter.everyAyahFolder,
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber
        )
        val ayahs = (_activeSurahState.value.loadState as? SurahLoadState.Success)?.ayahs.orEmpty()
        val idx = ayahs.indexOfFirst { it.ayahNumber == ayah.ayahNumber }
        if (idx >= 0) {
            _activeSurahState.update { it.copy(selectedAyahIndex = idx) }
        }
        audioManager.playQariAyah(playableSource, ayah.surahNumber, ayah.ayahNumber, resetRepeat = true)
    }

    private fun advanceToNextAyahAndPlay(continuousLoop: Boolean) {
        val state = _activeSurahState.value
        val ayahs = (state.loadState as? SurahLoadState.Success)?.ayahs ?: return
        if (ayahs.isEmpty()) return

        val startAyah = state.rangeStartAyah
        val endAyah = state.rangeEndAyah
        if (startAyah != null && endAyah != null) {
            val lo = minOf(startAyah, endAyah).coerceIn(1, ayahs.size)
            val hi = maxOf(startAyah, endAyah).coerceIn(1, ayahs.size)
            val currentNum = ayahs.getOrNull(state.selectedAyahIndex)?.ayahNumber ?: lo
            val nextNum = if (currentNum < hi) currentNum + 1 else lo
            if (nextNum == lo && !continuousLoop) {
                // Finished one range cycle, enable continuous feel only if requested
                audioManager.incrementSurahCycle()
            } else if (nextNum == lo) {
                audioManager.incrementSurahCycle()
            }
            val targetIdx = ayahs.indexOfFirst { it.ayahNumber == nextNum }.coerceAtLeast(0)
            _activeSurahState.update { it.copy(selectedAyahIndex = targetIdx) }
            playAyah(ayahs[targetIdx])
            return
        }

        val nextIdx = state.selectedAyahIndex + 1
        if (nextIdx < ayahs.size) {
            _activeSurahState.update { it.copy(selectedAyahIndex = nextIdx) }
            playAyah(ayahs[nextIdx])
        } else if (continuousLoop) {
            audioManager.incrementSurahCycle()
            _activeSurahState.update { it.copy(selectedAyahIndex = 0) }
            playAyah(ayahs.first())
        } else {
            _activeSurahState.update { it.copy(showCelebrationDialog = true) }
            viewModelScope.launch {
                repository.markAyahPracticed(state.surahMeta.number, ayahs.last().ayahNumber, false)
            }
        }
    }

    fun setAyahRange(startAyah: Int, endAyah: Int) {
        val state = _activeSurahState.value
        val ayahs = (state.loadState as? SurahLoadState.Success)?.ayahs ?: return
        val lo = minOf(startAyah, endAyah).coerceIn(1, ayahs.size)
        val hi = maxOf(startAyah, endAyah).coerceIn(1, ayahs.size)
        val idx = ayahs.indexOfFirst { it.ayahNumber == lo }.coerceAtLeast(0)
        _activeSurahState.update {
            it.copy(
                rangeStartAyah = lo,
                rangeEndAyah = hi,
                selectedAyahIndex = idx,
                autoAdvance = true,
                statusBanner = "تکرار بازه آیه $lo تا $hi فعال شد!"
            )
        }
        audioManager.setAutoAdvance(true)
        audioManager.setContinuousSurahLoop(true)
    }

    fun clearAyahRange() {
        _activeSurahState.update {
            it.copy(rangeStartAyah = null, rangeEndAyah = null, statusBanner = null)
        }
    }

    fun toggleFavoriteAyah(ayah: AyahItem) {
        val isFav = favoriteAyahs.value.any {
            it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber
        }
        viewModelScope.launch {
            repository.toggleFavoriteAyah(ayah, isFav)
        }
    }

    fun removeFavorite(favorite: FavoriteAyahEntity) {
        viewModelScope.launch { repository.removeFavorite(favorite) }
    }

    fun setRepeatTarget(count: Int) {
        audioManager.setRepeatTarget(count)
    }

    fun setPlaybackSpeed(speed: Float) {
        audioManager.setPlaybackSpeed(speed)
        viewModelScope.launch {
            repository.updateSettings { it.copy(playbackSpeed = speed) }
        }
    }

    fun toggleContinuousSurahLoop() {
        val next = !audioManager.state.value.continuousSurahLoop
        audioManager.setContinuousSurahLoop(next)
        if (next && !_activeSurahState.value.autoAdvance) {
            _activeSurahState.update { it.copy(autoAdvance = true) }
            audioManager.setAutoAdvance(true)
        }
    }

    fun toggleRepeatPause() {
        val next = !audioManager.state.value.repeatPauseEnabled
        audioManager.setRepeatPauseEnabled(next)
        viewModelScope.launch {
            repository.updateSettings { it.copy(repeatPauseEnabled = next) }
        }
    }

    fun toggleAutoAdvance() {
        val next = !_activeSurahState.value.autoAdvance
        _activeSurahState.update { it.copy(autoAdvance = next) }
        audioManager.setAutoAdvance(next)
        if (!next && audioManager.state.value.continuousSurahLoop) {
            audioManager.setContinuousSurahLoop(false)
        }
    }

    fun toggleViewMode() {
        _activeSurahState.update { it.copy(isFlashcardMode = !it.isFlashcardMode) }
    }

    fun toggleHideArabicForTest() {
        _activeSurahState.update { it.copy(isArabicHiddenForTest = !it.isArabicHiddenForTest) }
    }

    fun toggleSurahMemorized() {
        val meta = _activeSurahState.value.surahMeta
        val current = surahsWithProgress.value.firstOrNull { it.meta.number == meta.number }
        val target = !(current?.isMemorized ?: false)
        viewModelScope.launch {
            repository.setSurahMemorized(meta.number, target)
            if (target) {
                _activeSurahState.update { it.copy(showCelebrationDialog = true) }
            }
        }
    }

    fun dismissCelebration() {
        _activeSurahState.update { it.copy(showCelebrationDialog = false) }
    }

    fun stopAudio() {
        audioManager.stop()
    }

    fun clearAudioError() {
        audioManager.clearError()
        recorderManager.clearError()
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(selectedReciterId = reciterId) }
        }
    }

    fun toggleTranslation() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(showTranslation = !it.showTranslation) }
        }
    }

    fun adjustFontScale(delta: Float) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(fontSizeScale = (it.fontSizeScale + delta).coerceIn(0.85f, 1.45f))
            }
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(darkThemeEnabled = !it.darkThemeEnabled) }
        }
    }

    // Profiles
    fun updateKidName(name: String) {
        viewModelScope.launch { repository.renameActiveProfile(name) }
    }

    fun addKidProfile(name: String, avatarHex: Long) {
        viewModelScope.launch { repository.addKidProfile(name, avatarHex) }
    }

    fun switchKidProfile(profileId: Long) {
        audioManager.stop()
        viewModelScope.launch { repository.switchActiveProfile(profileId) }
    }

    fun deleteKidProfile(profileId: Long) {
        viewModelScope.launch { repository.deleteKidProfile(profileId) }
    }

    fun updateDailyGoal(minutes: Int) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(dailyGoalMinutes = minutes.coerceIn(5, 30)) }
        }
    }

    fun toggleRecordingForActiveAyah() {
        val state = _activeSurahState.value
        val ayahs = (state.loadState as? SurahLoadState.Success)?.ayahs ?: return
        val currentAyah = ayahs.getOrElse(state.selectedAyahIndex) { return }
        if (recorderManager.state.value.isRecording) {
            val saved = recorderManager.stopRecording()
            if (saved != null) {
                viewModelScope.launch {
                    repository.saveRecording(
                        surahNumber = currentAyah.surahNumber,
                        ayahNumber = currentAyah.ayahNumber,
                        filePath = saved.filePath,
                        durationMs = saved.durationMs
                    )
                    _activeSurahState.update {
                        it.copy(statusBanner = "آفرین! صدای قشنگت ذخیره شد و ۱۰ امتیاز گرفتی.")
                    }
                }
            }
        } else {
            audioManager.stop()
            _activeSurahState.update { it.copy(statusBanner = null) }
            recorderManager.startRecording(
                surahNumber = currentAyah.surahNumber,
                ayahNumber = currentAyah.ayahNumber,
                scope = viewModelScope
            )
        }
    }

    fun clearStatusBanner() {
        _activeSurahState.update { it.copy(statusBanner = null) }
    }

    fun playRecording(recording: RecordingEntity) {
        if (recorderManager.state.value.isRecording) {
            recorderManager.stopRecording()
        }
        val audio = audioManager.state.value
        if (audio.source == PlaybackSource.RECORDING &&
            audio.currentRecordingId == recording.id &&
            (audio.isPlaying || audio.isPreparing)
        ) {
            audioManager.stop()
        } else {
            audioManager.playLocalRecording(recording.id, recording.filePath)
        }
    }

    fun compareSimultaneous(recording: RecordingEntity) {
        if (recorderManager.state.value.isRecording) {
            recorderManager.stopRecording()
        }
        val audio = audioManager.state.value
        if (audio.source == PlaybackSource.COMPARE_SIMULTANEOUS &&
            audio.currentRecordingId == recording.id
        ) {
            audioManager.stop()
            return
        }
        val reciter = Juz30SeedData.getReciter(userStats.value.selectedReciterId)
        val qariSource = audioCacheManager.getPlayableSource(
            reciterFolder = reciter.everyAyahFolder,
            surahNumber = recording.surahNumber,
            ayahNumber = recording.ayahNumber
        )
        audioManager.playSimultaneousComparison(
            recordingId = recording.id,
            qariSource = qariSource,
            kidFilePath = recording.filePath,
            surahNumber = recording.surahNumber,
            ayahNumber = recording.ayahNumber
        )
    }

    fun compareSequential(recording: RecordingEntity) {
        if (recorderManager.state.value.isRecording) {
            recorderManager.stopRecording()
        }
        val audio = audioManager.state.value
        if (audio.source == PlaybackSource.COMPARE_ALTERNATE &&
            audio.currentRecordingId == recording.id
        ) {
            audioManager.stop()
            return
        }
        val reciter = Juz30SeedData.getReciter(userStats.value.selectedReciterId)
        val qariSource = audioCacheManager.getPlayableSource(
            reciterFolder = reciter.everyAyahFolder,
            surahNumber = recording.surahNumber,
            ayahNumber = recording.ayahNumber
        )
        audioManager.playSequentialComparison(
            recordingId = recording.id,
            qariSource = qariSource,
            kidFilePath = recording.filePath,
            surahNumber = recording.surahNumber,
            ayahNumber = recording.ayahNumber
        )
    }

    fun setQariCompareVolume(volume: Float) {
        audioManager.setQariVolume(volume)
    }

    fun setKidCompareVolume(volume: Float) {
        audioManager.setKidVolume(volume)
    }

    fun deleteRecording(recording: RecordingEntity) {
        if (audioManager.state.value.currentRecordingId == recording.id) {
            audioManager.stop()
        }
        viewModelScope.launch {
            repository.deleteRecording(recording)
        }
    }

    // Quiz Engine (now 6 modes including VISUAL_WORDS!)
    fun startQuiz(mode: QuizMode, focusSurahNumber: Int? = null) {
        audioManager.stop()
        val folder = Juz30SeedData.getReciter(userStats.value.selectedReciterId).everyAyahFolder
        val questionCount = if (mode == QuizMode.VISUAL_WORDS) 6 else 5
        viewModelScope.launch {
            val questions = repository.generateQuizQuestions(
                mode = mode,
                focusSurahNumber = focusSurahNumber,
                questionCount = questionCount,
                resolveAudioSource = { s, a ->
                    audioCacheManager.getPlayableSource(folder, s, a)
                }
            )
            _quizState.value = QuizUiState(
                selectedMode = mode,
                isPlayingQuiz = true,
                isFinished = false,
                questions = questions,
                currentIndex = 0,
                selectedOptionIndex = null,
                selectedOrderIndices = emptyList(),
                isAnswerRevealed = false,
                isLastOrderCorrect = false,
                score = 0,
                comboStreak = 0,
                bestCombo = 0,
                lastStarsEarned = 0,
                focusSurahNumber = focusSurahNumber
            )
            if (mode == QuizMode.AUDIO_QUIZ) {
                questions.firstOrNull()?.let { q ->
                    if (!q.audioUrl.isNullOrBlank()) {
                        audioManager.playQuizAudio(q.audioUrl, q.surahNumber, q.audioAyahNumber)
                    }
                }
            }
        }
    }

    fun replayQuizAudio() {
        val q = _quizState.value.questions.getOrNull(_quizState.value.currentIndex) ?: return
        val url = q.audioUrl ?: return
        audioManager.playQuizAudio(url, q.surahNumber, q.audioAyahNumber)
    }

    fun toggleOrderOption(optionIndex: Int) {
        val qState = _quizState.value
        if (qState.isAnswerRevealed) return
        val currentQ = qState.questions.getOrNull(qState.currentIndex) ?: return
        val currentSelection = qState.selectedOrderIndices.toMutableList()
        if (optionIndex in currentSelection) {
            currentSelection.remove(optionIndex)
            _quizState.update { it.copy(selectedOrderIndices = currentSelection) }
            return
        }
        currentSelection.add(optionIndex)
        if (currentSelection.size == currentQ.options.size) {
            val pickedTexts = currentSelection.map { currentQ.options[it] }
            val isCorrect = pickedTexts == currentQ.orderedAyahsCorrect
            _quizState.update {
                val nextCombo = if (isCorrect) it.comboStreak + 1 else 0
                it.copy(
                    selectedOrderIndices = currentSelection,
                    isAnswerRevealed = true,
                    isLastOrderCorrect = isCorrect,
                    score = if (isCorrect) it.score + 1 else it.score,
                    comboStreak = nextCombo,
                    bestCombo = maxOf(it.bestCombo, nextCombo)
                )
            }
        } else {
            _quizState.update { it.copy(selectedOrderIndices = currentSelection) }
        }
    }

    fun submitQuizAnswer(optionIndex: Int) {
        val qState = _quizState.value
        if (qState.isAnswerRevealed) return
        val currentQ = qState.questions.getOrNull(qState.currentIndex) ?: return
        val isCorrect = optionIndex == currentQ.correctIndex
        audioManager.stop()
        _quizState.update {
            val nextCombo = if (isCorrect) it.comboStreak + 1 else 0
            it.copy(
                selectedOptionIndex = optionIndex,
                isAnswerRevealed = true,
                score = if (isCorrect) it.score + 1 else it.score,
                comboStreak = nextCombo,
                bestCombo = maxOf(it.bestCombo, nextCombo)
            )
        }
    }

    fun nextQuizQuestion() {
        val qState = _quizState.value
        val nextIdx = qState.currentIndex + 1
        audioManager.stop()
        if (nextIdx < qState.questions.size) {
            _quizState.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    selectedOrderIndices = emptyList(),
                    isAnswerRevealed = false,
                    isLastOrderCorrect = false
                )
            }
            val nextQ = qState.questions[nextIdx]
            if (nextQ.mode == QuizMode.AUDIO_QUIZ && !nextQ.audioUrl.isNullOrBlank()) {
                audioManager.playQuizAudio(nextQ.audioUrl, nextQ.surahNumber, nextQ.audioAyahNumber)
            }
        } else {
            viewModelScope.launch {
                val stars = repository.saveQuizResult(
                    mode = qState.selectedMode,
                    score = qState.score,
                    totalQuestions = qState.questions.size
                )
                _quizState.update {
                    it.copy(isFinished = true, lastStarsEarned = stars)
                }
            }
        }
    }

    fun exitQuizToMenu() {
        audioManager.stop()
        _quizState.update {
            QuizUiState(selectedMode = it.selectedMode)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
        recorderManager.release()
    }
}
