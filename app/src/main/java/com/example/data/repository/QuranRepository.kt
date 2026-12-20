package com.example.data.repository

import com.example.data.local.CachedAyahEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.Juz30SeedData
import com.example.data.local.KidProfileEntity
import com.example.data.local.QuranDao
import com.example.data.local.QuizResultEntity
import com.example.data.local.RecordingEntity
import com.example.data.local.SurahProgressEntity
import com.example.data.local.UserStatsEntity
import com.example.data.model.AyahItem
import com.example.data.model.BadgeInfo
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.data.model.QuizMode
import com.example.data.model.QuizQuestion
import com.example.data.model.SurahWithProgress
import com.example.data.model.VisualWordIcon
import com.example.data.model.VisualWordOption
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class QuranRepository(
    private val dao: QuranDao,
    private val api: AlQuranApiService
) {

    val userStats: Flow<UserStatsEntity> = dao.observeUserStats().map { stats ->
        stats ?: UserStatsEntity()
    }

    val allProfiles: Flow<List<KidProfileEntity>> = dao.observeAllProfiles()

    val activeProfileId: Flow<Long> = userStats.map { it.activeProfileId }.distinctUntilChanged()

    val activeProfile: Flow<KidProfileEntity> = combine(allProfiles, activeProfileId) { profiles, activeId ->
        profiles.firstOrNull { it.id == activeId }
            ?: profiles.firstOrNull()
            ?: KidProfileEntity(id = 1L, name = "قهرمان قرآن")
    }

    val allSurahsWithProgress: Flow<List<SurahWithProgress>> =
        activeProfileId.flatMapLatest { profileId ->
            dao.observeProgressForProfile(profileId).map { progressList ->
                val progressMap = progressList.associateBy { it.surahNumber }
                Juz30SeedData.surahs.map { meta ->
                    val p = progressMap[meta.number]
                    val practicedCount = p?.practicedAyahsCsv
                        ?.split(",")
                        ?.filter { it.isNotBlank() }
                        ?.distinct()
                        ?.size ?: 0
                    SurahWithProgress(
                        meta = meta,
                        isMemorized = p?.isMemorized == true,
                        practicedCount = practicedCount.coerceAtMost(meta.ayahCount),
                        starsEarned = p?.starsEarned ?: 0,
                        listenCount = p?.listenCount ?: 0,
                        lastPracticedAt = p?.lastPracticedAt ?: 0L
                    )
                }
            }
        }

    val favoriteAyahs: Flow<List<FavoriteAyahEntity>> =
        activeProfileId.flatMapLatest { profileId ->
            dao.observeFavoritesForProfile(profileId)
        }

    val recordings: Flow<List<RecordingEntity>> =
        activeProfileId.flatMapLatest { profileId ->
            dao.observeRecordingsForProfile(profileId)
        }

    val quizResults: Flow<List<QuizResultEntity>> =
        activeProfileId.flatMapLatest { profileId ->
            dao.observeQuizResultsForProfile(profileId)
        }

    val totalStars: Flow<Int> = combine(allSurahsWithProgress, activeProfile) { surahs, profile ->
        surahs.sumOf { it.starsEarned } + profile.bonusStars
    }

    val badges: Flow<List<BadgeInfo>> = combine(
        allSurahsWithProgress,
        activeProfile,
        recordings,
        quizResults,
        totalStars
    ) { surahs, profile, recs, quizzes, stars ->
        val memorizedCount = surahs.count { it.isMemorized }
        val perfectQuiz = quizzes.any { it.score == it.totalQuestions && it.totalQuestions > 0 }
        listOf(
            BadgeInfo(
                id = "first_surah",
                titleFa = "اولین سوره",
                descFa = "یک سوره را کامل حفظ کن",
                iconKey = "menu_book",
                isUnlocked = memorizedCount >= 1,
                progressText = "${memorizedCount.coerceAtMost(1).toPersianDigits()} از ۱"
            ),
            BadgeInfo(
                id = "ten_stars",
                titleFa = "ستاره‌چین کوچک",
                descFa = "۱۰ ستاره درخشنده جمع کن",
                iconKey = "star",
                isUnlocked = stars >= 10,
                progressText = "${stars.coerceAtMost(10).toPersianDigits()} از ۱۰"
            ),
            BadgeInfo(
                id = "first_voice",
                titleFa = "صدای بلبل",
                descFa = "اولین صدای روخوانی‌ات را ضبط کن",
                iconKey = "mic",
                isUnlocked = recs.isNotEmpty(),
                progressText = "${recs.size.coerceAtMost(1).toPersianDigits()} از ۱"
            ),
            BadgeInfo(
                id = "repeat_master",
                titleFa = "استاد تکرار",
                descFa = "۲۰ بار آیات را تکرار کن",
                iconKey = "repeat",
                isUnlocked = profile.totalRepeatsCompleted >= 20,
                progressText = "${profile.totalRepeatsCompleted.coerceAtMost(20).toPersianDigits()} از ۲۰"
            ),
            BadgeInfo(
                id = "quiz_champ",
                titleFa = "قهرمان آزمون",
                descFa = "یک آزمون را بدون غلط تمام کن",
                iconKey = "trophy",
                isUnlocked = perfectQuiz,
                progressText = if (perfectQuiz) "گرفتی!" else "ادامه بده"
            ),
            BadgeInfo(
                id = "five_surahs",
                titleFa = "حافظ درخشان",
                descFa = "۵ سوره از جزء ۳۰ را حفظ کن",
                iconKey = "workspace_premium",
                isUnlocked = memorizedCount >= 5,
                progressText = "${memorizedCount.coerceAtMost(5).toPersianDigits()} از ۵"
            )
        )
    }

    suspend fun ensureInitialized() = withContext(Dispatchers.IO) {
        val currentStats = dao.getUserStats()
        if (currentStats == null) {
            val profileId = dao.insertProfile(
                KidProfileEntity(
                    id = 1L,
                    name = "قهرمان قرآن",
                    lastActiveDayKey = todayKey()
                )
            )
            dao.upsertUserStats(
                UserStatsEntity(
                    activeProfileId = profileId,
                    lastActiveDayKey = todayKey()
                )
            )
        } else {
            val profiles = dao.getAllProfiles()
            if (profiles.isEmpty()) {
                val createdId = dao.insertProfile(
                    KidProfileEntity(
                        id = 1L,
                        name = currentStats.kidName,
                        totalPoints = currentStats.totalPoints,
                        bonusStars = currentStats.bonusStars,
                        totalRepeatsCompleted = currentStats.totalRepeatsCompleted,
                        streakDays = currentStats.streakDays,
                        lastActiveDayKey = currentStats.lastActiveDayKey.ifBlank { todayKey() },
                        lastSurahNumber = currentStats.lastSurahNumber
                    )
                )
                dao.upsertUserStats(currentStats.copy(activeProfileId = createdId))
            } else {
                updateActiveProfileStreakIfNeeded(currentStats.activeProfileId)
            }
        }

        // Pre-seed bundled starter Surahs (103–114) into Room for offline instant access
        val seedEntities = mutableListOf<CachedAyahEntity>()
        Juz30SeedData.starterAyahs.forEach { (surahNum, ayahs) ->
            val existing = dao.getAyahsForSurah(surahNum)
            if (existing.isEmpty()) {
                seedEntities += ayahs.map {
                    CachedAyahEntity(
                        surahNumber = it.surahNumber,
                        ayahNumber = it.ayahNumber,
                        arabicText = it.arabicText,
                        persianText = it.persianText,
                        edition = "seed"
                    )
                }
            }
        }
        if (seedEntities.isNotEmpty()) {
            dao.insertAyahs(seedEntities)
        }
    }

    private suspend fun currentProfileId(): Long {
        val stats = dao.getUserStats() ?: return 1L
        return dao.getProfile(stats.activeProfileId)?.id
            ?: dao.getAllProfiles().firstOrNull()?.id
            ?: 1L
    }

    private suspend fun getOrCreateProfile(profileId: Long): KidProfileEntity {
        return dao.getProfile(profileId) ?: KidProfileEntity(
            id = profileId,
            name = "قهرمان قرآن",
            lastActiveDayKey = todayKey()
        ).also { dao.insertProfile(it) }
    }

    private suspend fun updateActiveProfileStreakIfNeeded(profileId: Long) {
        val profile = dao.getProfile(profileId) ?: return
        val today = todayKey()
        if (profile.lastActiveDayKey == today) return
        val newStreak = if (profile.lastActiveDayKey.isBlank()) 1 else profile.streakDays + 1
        dao.insertProfile(profile.copy(streakDays = newStreak, lastActiveDayKey = today))
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // Kid Profile Management
    suspend fun addKidProfile(name: String, avatarHex: Long): Long = withContext(Dispatchers.IO) {
        val cleanName = name.trim().ifBlank { "قهرمان کوچک" }.take(20)
        val newId = dao.insertProfile(
            KidProfileEntity(
                name = cleanName,
                avatarHex = avatarHex,
                lastActiveDayKey = todayKey()
            )
        )
        switchActiveProfile(newId)
        newId
    }

    suspend fun switchActiveProfile(profileId: Long) = withContext(Dispatchers.IO) {
        val profile = dao.getProfile(profileId) ?: return@withContext
        val stats = dao.getUserStats() ?: UserStatsEntity()
        dao.upsertUserStats(
            stats.copy(
                activeProfileId = profile.id,
                kidName = profile.name,
                lastSurahNumber = profile.lastSurahNumber
            )
        )
        updateActiveProfileStreakIfNeeded(profile.id)
    }

    suspend fun renameActiveProfile(name: String) = withContext(Dispatchers.IO) {
        val clean = name.trim().ifBlank { "قهرمان قرآن" }.take(24)
        val pId = currentProfileId()
        val profile = getOrCreateProfile(pId)
        dao.insertProfile(profile.copy(name = clean))
        val stats = dao.getUserStats() ?: UserStatsEntity()
        dao.upsertUserStats(stats.copy(kidName = clean))
    }

    suspend fun deleteKidProfile(profileId: Long) = withContext(Dispatchers.IO) {
        val profiles = dao.getAllProfiles()
        if (profiles.size <= 1) return@withContext
        dao.deleteProfile(profileId)
        val stats = dao.getUserStats() ?: UserStatsEntity()
        if (stats.activeProfileId == profileId) {
            val fallback = dao.getAllProfiles().firstOrNull() ?: return@withContext
            switchActiveProfile(fallback.id)
        }
    }

    // Favorite Ayahs
    suspend fun toggleFavoriteAyah(ayah: AyahItem, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        val pId = currentProfileId()
        if (currentlyFavorite) {
            dao.deleteFavorite(pId, ayah.surahNumber, ayah.ayahNumber)
        } else {
            dao.insertFavorite(
                FavoriteAyahEntity(
                    profileId = pId,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    arabicText = ayah.arabicText,
                    persianText = ayah.persianText
                )
            )
        }
    }

    suspend fun removeFavorite(favorite: FavoriteAyahEntity) = withContext(Dispatchers.IO) {
        dao.deleteFavorite(favorite.profileId, favorite.surahNumber, favorite.ayahNumber)
    }

    suspend fun loadSurahAyahs(surahNumber: Int): Result<List<AyahItem>> =
        withContext(Dispatchers.IO) {
            val cached = dao.getAyahsForSurah(surahNumber)
            if (cached.isNotEmpty()) {
                return@withContext Result.success(
                    cached.map { AyahItem(it.surahNumber, it.ayahNumber, it.arabicText, it.persianText) }
                )
            }
            val seed = Juz30SeedData.starterAyahs[surahNumber]
            if (!seed.isNullOrEmpty()) {
                dao.insertAyahs(
                    seed.map {
                        CachedAyahEntity(it.surahNumber, it.ayahNumber, it.arabicText, it.persianText, "seed")
                    }
                )
                return@withContext Result.success(seed)
            }
            runCatching {
                val response = api.getSurahWithPersianTranslation(surahNumber)
                val arabicDto = response.data.getOrNull(0)
                    ?: error("متن عربی سوره دریافت نشد")
                val persianDto = response.data.getOrNull(1)
                val entities = arabicDto.ayahs.mapIndexed { idx, ar ->
                    val cleanedArabic = ar.text
                        .removePrefix("\uFEFF")
                        .let { text ->
                            if (surahNumber != 1 && surahNumber != 9 && ar.numberInSurah == 1) {
                                stripLeadingBismillah(text)
                            } else text
                        }
                    val faText = persianDto?.ayahs?.getOrNull(idx)?.text?.trim().orEmpty()
                    CachedAyahEntity(
                        surahNumber = surahNumber,
                        ayahNumber = ar.numberInSurah,
                        arabicText = cleanedArabic.trim(),
                        persianText = faText,
                        edition = "api_makarem"
                    )
                }
                dao.insertAyahs(entities)
                entities.map { AyahItem(it.surahNumber, it.ayahNumber, it.arabicText, it.persianText) }
            }
        }

    private fun stripLeadingBismillah(raw: String): String {
        val prefixes = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ "
        )
        for (p in prefixes) {
            if (raw.startsWith(p)) return raw.removePrefix(p).trim()
        }
        return raw.trim()
    }

    suspend fun markAyahPracticed(surahNumber: Int, ayahNumber: Int, isRepeatCompletion: Boolean = false) =
        withContext(Dispatchers.IO) {
            val pId = currentProfileId()
            val meta = Juz30SeedData.getSurahMeta(surahNumber)
            val current = dao.getProgress(pId, surahNumber)
                ?: SurahProgressEntity(profileId = pId, surahNumber = surahNumber)
            val practicedSet = current.practicedAyahsCsv
                .split(",")
                .filter { it.isNotBlank() }
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            practicedSet.add(ayahNumber)
            val ratio = practicedSet.size.toFloat() / meta.ayahCount.coerceAtLeast(1)
            val autoStars = when {
                current.isMemorized || ratio >= 1f -> 3
                ratio >= 0.6f -> 2
                ratio >= 0.2f -> 1
                else -> 0
            }
            dao.upsertProgress(
                current.copy(
                    practicedAyahsCsv = practicedSet.sorted().joinToString(","),
                    starsEarned = maxOf(current.starsEarned, autoStars),
                    listenCount = current.listenCount + 1,
                    lastPracticedAt = System.currentTimeMillis()
                )
            )
            val profile = getOrCreateProfile(pId)
            dao.insertProfile(
                profile.copy(
                    totalPoints = profile.totalPoints + 2,
                    totalRepeatsCompleted = profile.totalRepeatsCompleted + if (isRepeatCompletion) 1 else 0,
                    lastSurahNumber = surahNumber
                )
            )
        }

    suspend fun setSurahMemorized(surahNumber: Int, memorized: Boolean) = withContext(Dispatchers.IO) {
        val pId = currentProfileId()
        val meta = Juz30SeedData.getSurahMeta(surahNumber)
        val current = dao.getProgress(pId, surahNumber)
            ?: SurahProgressEntity(profileId = pId, surahNumber = surahNumber)
        val fullCsv = (1..meta.ayahCount).joinToString(",")
        dao.upsertProgress(
            current.copy(
                isMemorized = memorized,
                practicedAyahsCsv = if (memorized) fullCsv else current.practicedAyahsCsv,
                starsEarned = if (memorized) 3 else current.starsEarned.coerceAtMost(2),
                lastPracticedAt = System.currentTimeMillis()
            )
        )
        if (memorized) {
            val profile = getOrCreateProfile(pId)
            dao.insertProfile(
                profile.copy(
                    totalPoints = profile.totalPoints + 25,
                    lastSurahNumber = surahNumber
                )
            )
        }
    }

    suspend fun setLastSurah(surahNumber: Int) = withContext(Dispatchers.IO) {
        val pId = currentProfileId()
        val profile = getOrCreateProfile(pId)
        dao.insertProfile(profile.copy(lastSurahNumber = surahNumber))
        val stats = dao.getUserStats() ?: UserStatsEntity()
        dao.upsertUserStats(stats.copy(lastSurahNumber = surahNumber))
    }

    suspend fun saveRecording(surahNumber: Int, ayahNumber: Int, filePath: String, durationMs: Long) =
        withContext(Dispatchers.IO) {
            val pId = currentProfileId()
            dao.insertRecording(
                RecordingEntity(
                    profileId = pId,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    filePath = filePath,
                    durationMs = durationMs
                )
            )
            val profile = getOrCreateProfile(pId)
            dao.insertProfile(profile.copy(totalPoints = profile.totalPoints + 10))
        }

    suspend fun deleteRecording(recording: RecordingEntity) = withContext(Dispatchers.IO) {
        runCatching { File(recording.filePath).delete() }
        dao.deleteRecordingById(recording.id)
    }

    suspend fun saveQuizResult(mode: QuizMode, score: Int, totalQuestions: Int): Int =
        withContext(Dispatchers.IO) {
            val pId = currentProfileId()
            val starsEarned = when {
                score == totalQuestions && totalQuestions > 0 -> 3
                score >= (totalQuestions * 0.6f) -> 2
                score >= 1 -> 1
                else -> 0
            }
            dao.insertQuizResult(
                QuizResultEntity(
                    profileId = pId,
                    modeName = mode.name,
                    score = score,
                    totalQuestions = totalQuestions,
                    starsEarned = starsEarned
                )
            )
            val profile = getOrCreateProfile(pId)
            dao.insertProfile(
                profile.copy(
                    totalPoints = profile.totalPoints + (score * 8),
                    bonusStars = profile.bonusStars + starsEarned
                )
            )
            starsEarned
        }

    suspend fun updateSettings(transform: (UserStatsEntity) -> UserStatsEntity) =
        withContext(Dispatchers.IO) {
            val current = dao.getUserStats() ?: UserStatsEntity()
            dao.upsertUserStats(transform(current))
        }

    suspend fun generateQuizQuestions(
        mode: QuizMode,
        focusSurahNumber: Int? = null,
        questionCount: Int = 5,
        resolveAudioSource: (surah: Int, ayah: Int) -> String = { _, _ -> "" }
    ): List<QuizQuestion> = withContext(Dispatchers.IO) {
        val poolAyahs = if (focusSurahNumber != null) {
            loadSurahAyahs(focusSurahNumber).getOrNull().orEmpty().ifEmpty {
                Juz30SeedData.starterAyahs.values.flatten()
            }
        } else {
            Juz30SeedData.starterAyahs.values.flatten()
        }
        val allStarterAyahs = Juz30SeedData.starterAyahs.values.flatten()
        val allStarterSurahs = Juz30SeedData.starterAyahs.keys.map { Juz30SeedData.getSurahMeta(it) }

        val questions = mutableListOf<QuizQuestion>()
        var qId = 1

        if (mode == QuizMode.ORDER_AYAHS) {
            val candidateSurahs = if (focusSurahNumber != null) {
                listOf(focusSurahNumber)
            } else {
                Juz30SeedData.starterAyahs.keys.shuffled()
            }
            for (sNum in candidateSurahs) {
                if (questions.size >= 3) break
                val sAyahs = loadSurahAyahs(sNum).getOrNull().orEmpty()
                if (sAyahs.size < 3) continue
                val takeCount = sAyahs.size.coerceAtMost(4)
                val maxStart = (sAyahs.size - takeCount).coerceAtLeast(0)
                val startIdx = if (maxStart == 0) 0 else (0..maxStart).random()
                val slice = sAyahs.subList(startIdx, startIdx + takeCount)
                val correctTexts = slice.map { it.arabicText }
                var shuffledTexts = correctTexts.shuffled()
                if (shuffledTexts == correctTexts && shuffledTexts.size >= 2) {
                    shuffledTexts = shuffledTexts.reversed()
                }
                val meta = Juz30SeedData.getSurahMeta(sNum)
                questions += QuizQuestion(
                    id = qId++,
                    mode = QuizMode.ORDER_AYAHS,
                    surahNumber = sNum,
                    surahNameFa = meta.persianName,
                    promptArabic = "سوره ${meta.arabicName}",
                    promptFa = "آیات زیر از سوره ${meta.persianName} را به ترتیب درست لمس کن:",
                    options = shuffledTexts,
                    correctIndex = 0,
                    encouragementFa = "آفرین! ترتیب آیات سوره ${meta.persianName} را دقیق چیدی!",
                    orderedAyahsCorrect = correctTexts
                )
            }
            return@withContext questions
        }

        if (mode == QuizMode.VISUAL_WORDS) {
            val allItems = visualWordQuizItems()
            val candidateItems = if (focusSurahNumber != null) {
                val matching = allItems.filter { it.surahNumber == focusSurahNumber }
                if (matching.isNotEmpty()) matching else allItems
            } else {
                allItems
            }.shuffled().take(questionCount.coerceAtLeast(6))

            val allOptionsPool = allItems.map { it.correctOption }
            for (item in candidateItems) {
                val distractors = allOptionsPool
                    .filter { it.icon != item.correctOption.icon }
                    .shuffled()
                    .take(3)
                val visualChoices = (distractors + item.correctOption).shuffled()
                val correctIdx = visualChoices.indexOfFirst { it.icon == item.correctOption.icon }
                val meta = Juz30SeedData.getSurahMeta(item.surahNumber)
                questions += QuizQuestion(
                    id = qId++,
                    mode = QuizMode.VISUAL_WORDS,
                    surahNumber = item.surahNumber,
                    surahNameFa = meta.persianName,
                    promptArabic = item.blankedAyah,
                    promptFa = "تصویر و کلمه درست برای این آیه از سوره ${meta.persianName} کدام است؟",
                    options = visualChoices.map { it.wordArabic },
                    correctIndex = correctIdx,
                    encouragementFa = "آفرین قهرمان! «${item.correctOption.wordArabic}» یعنی «${item.correctOption.meaningFa}»!",
                    visualOptions = visualChoices,
                    audioUrl = resolveAudioSource(item.surahNumber, item.ayahNumber),
                    audioAyahNumber = item.ayahNumber
                )
            }
            return@withContext questions
        }

        val shuffled = poolAyahs.shuffled()
        for (ayah in shuffled) {
            if (questions.size >= questionCount) break
            val meta = Juz30SeedData.getSurahMeta(ayah.surahNumber)
            when (mode) {
                QuizMode.GUESS_SURAH -> {
                    val distractors = allStarterSurahs
                        .filter { it.number != meta.number }
                        .shuffled()
                        .take(3)
                        .map { "سوره ${it.persianName}" }
                    val correct = "سوره ${meta.persianName}"
                    val options = (distractors + correct).shuffled()
                    questions += QuizQuestion(
                        id = qId++,
                        mode = mode,
                        surahNumber = ayah.surahNumber,
                        surahNameFa = meta.persianName,
                        promptArabic = ayah.arabicText,
                        promptFa = "این آیه زیبا مال کدام سوره است؟",
                        options = options,
                        correctIndex = options.indexOf(correct),
                        encouragementFa = "آفرین! این آیه از سوره ${meta.persianName} است."
                    )
                }

                QuizMode.AUDIO_QUIZ -> {
                    val distractors = allStarterSurahs
                        .filter { it.number != meta.number }
                        .shuffled()
                        .take(3)
                        .map { "سوره ${it.persianName}" }
                    val correct = "سوره ${meta.persianName}"
                    val options = (distractors + correct).shuffled()
                    val source = resolveAudioSource(ayah.surahNumber, ayah.ayahNumber)
                    questions += QuizQuestion(
                        id = qId++,
                        mode = QuizMode.AUDIO_QUIZ,
                        surahNumber = ayah.surahNumber,
                        surahNameFa = meta.persianName,
                        promptArabic = ayah.arabicText,
                        promptFa = "به تلاوت گوش بده! این آیه از کدام سوره است؟",
                        options = options,
                        correctIndex = options.indexOf(correct),
                        encouragementFa = "گوش تیز! این تلاوت از سوره ${meta.persianName} بود.",
                        audioUrl = source,
                        audioAyahNumber = ayah.ayahNumber
                    )
                }

                QuizMode.MEANING_MATCH -> {
                    val distractors = allStarterAyahs
                        .filter { it.persianText != ayah.persianText && it.persianText.length < 75 }
                        .shuffled()
                        .take(3)
                        .map { it.persianText }
                    if (distractors.size < 3) continue
                    val options = (distractors + ayah.persianText).shuffled()
                    questions += QuizQuestion(
                        id = qId++,
                        mode = mode,
                        surahNumber = ayah.surahNumber,
                        surahNameFa = meta.persianName,
                        promptArabic = ayah.arabicText,
                        promptFa = "معنی فارسی این آیه چیست؟",
                        options = options,
                        correctIndex = options.indexOf(ayah.persianText),
                        encouragementFa = "عالی بود! معنی آیه را درست شناختی."
                    )
                }

                QuizMode.COMPLETE_AYAH -> {
                    val words = ayah.arabicText.split(" ").filter { it.isNotBlank() }
                    if (words.size < 3) continue
                    val hideIdx = (1 until words.size).random()
                    val targetWord = words[hideIdx]
                    val blanked = words.mapIndexed { idx, w -> if (idx == hideIdx) "••••••" else w }
                        .joinToString(" ")
                    val otherWords = allStarterAyahs
                        .flatMap { it.arabicText.split(" ") }
                        .filter { it.length >= 3 && it != targetWord }
                        .distinct()
                        .shuffled()
                        .take(3)
                    if (otherWords.size < 3) continue
                    val options = (otherWords + targetWord).shuffled()
                    questions += QuizQuestion(
                        id = qId++,
                        mode = mode,
                        surahNumber = ayah.surahNumber,
                        surahNameFa = meta.persianName,
                        promptArabic = blanked,
                        promptFa = "کلمه‌ی گمشده در این آیه از سوره ${meta.persianName} کدام است؟",
                        options = options,
                        correctIndex = options.indexOf(targetWord),
                        encouragementFa = "ماشاالله! کلمه درست «$targetWord» بود."
                    )
                }

                QuizMode.ORDER_AYAHS -> Unit
                QuizMode.VISUAL_WORDS -> Unit
            }
        }
        questions
    }

    private data class VisualWordQuestionSeed(
        val surahNumber: Int,
        val ayahNumber: Int,
        val blankedAyah: String,
        val correctOption: VisualWordOption
    )

    private fun visualWordQuizItems(): List<VisualWordQuestionSeed> = listOf(
        VisualWordQuestionSeed(114, 1, "قُلْ أَعُوذُ بِرَبِّ ••••••", VisualWordOption("النَّاسِ", "مردم", VisualWordIcon.PEOPLE, 0xFF0D9488)),
        VisualWordQuestionSeed(113, 1, "قُلْ أَعُوذُ بِرَبِّ ••••••", VisualWordOption("الْفَلَقِ", "سپیده‌دم", VisualWordIcon.DAWN, 0xFFF59E0B)),
        VisualWordQuestionSeed(108, 1, "إِنَّا أَعْطَيْنَاكَ ••••••", VisualWordOption("الْكَوْثَرَ", "چشمه خیر و برکت", VisualWordIcon.FOUNTAIN, 0xFF0EA5E9)),
        VisualWordQuestionSeed(105, 1, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ ••••••", VisualWordOption("الْفِيلِ", "فیل", VisualWordIcon.ELEPHANT, 0xFF7C3AED)),
        VisualWordQuestionSeed(111, 3, "سَيَصْلَىٰ •••••• ذَاتَ لَهَبٍ", VisualWordOption("نَارًا", "آتش", VisualWordIcon.FIRE, 0xFFF97316)),
        VisualWordQuestionSeed(103, 1, "وَ•••••• إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", VisualWordOption("الْعَصْرِ", "زمان و عصر", VisualWordIcon.HOURGLASS, 0xFF10B981)),
        VisualWordQuestionSeed(114, 5, "الَّذِي يُوَسْوِسُ فِي •••••• النَّاسِ", VisualWordOption("صُدُورِ", "سینه‌ها و دل‌ها", VisualWordIcon.HEART, 0xFFE11D48)),
        VisualWordQuestionSeed(91, 1, "وَ•••••• وَضُحَاهَا", VisualWordOption("الشَّمْسِ", "خورشید", VisualWordIcon.SUN, 0xFFD97706)),
        VisualWordQuestionSeed(91, 2, "وَ•••••• إِذَا تَلَاهَا", VisualWordOption("الْقَمَرِ", "ماه", VisualWordIcon.MOON, 0xFF6366F1)),
        VisualWordQuestionSeed(92, 1, "وَ•••••• إِذَا يَغْشَىٰ", VisualWordOption("اللَّيْلِ", "شب پرستاره", VisualWordIcon.NIGHT, 0xFF334155)),
        VisualWordQuestionSeed(105, 3, "وَأَرْسَلَ عَلَيْهِمْ •••••• أَبَابِيلَ", VisualWordOption("طَيْرًا", "پرندگان", VisualWordIcon.BIRD, 0xFFEC4899)),
        VisualWordQuestionSeed(86, 1, "وَ•••••• وَالطَّارِقِ", VisualWordOption("السَّمَاءِ", "آسمان", VisualWordIcon.SKY, 0xFF0284C7)),
        VisualWordQuestionSeed(105, 4, "تَرْمِيهِم بِ•••••• مِّن سِجِّيلٍ", VisualWordOption("حِجَارَةٍ", "سنگریزه", VisualWordIcon.STONE, 0xFF64748B)),
        VisualWordQuestionSeed(78, 7, "وَ•••••• أَوْتَادًا", VisualWordOption("الْجِبَالَ", "کوه‌ها", VisualWordIcon.MOUNTAIN, 0xFF0F766E)),
        VisualWordQuestionSeed(95, 1, "وَ•••••• وَالزَّيْتُونِ", VisualWordOption("التِّينِ", "انجیر", VisualWordIcon.FIG, 0xFF8B5CF6)),
        VisualWordQuestionSeed(106, 3, "فَلْيَعْبُدُوا رَبَّ هَٰذَا ••••••", VisualWordOption("الْبَيْتِ", "خانه کعبه", VisualWordIcon.KAABA, 0xFF1F2937))
    )
}
