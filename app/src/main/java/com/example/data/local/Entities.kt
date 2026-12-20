package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kid_profiles")
data class KidProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "قهرمان قرآن",
    val avatarHex: Long = 0xFF0D9488,
    val totalPoints: Int = 0,
    val bonusStars: Int = 0,
    val totalRepeatsCompleted: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDayKey: String = "",
    val lastSurahNumber: Int = 114,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "surah_progress",
    primaryKeys = ["profileId", "surahNumber"]
)
data class SurahProgressEntity(
    val profileId: Long = 1L,
    val surahNumber: Int,
    val isMemorized: Boolean = false,
    val practicedAyahsCsv: String = "",
    val starsEarned: Int = 0,
    val listenCount: Int = 0,
    val lastPracticedAt: Long = 0L
)

@Entity(
    tableName = "cached_ayahs",
    primaryKeys = ["surahNumber", "ayahNumber"]
)
data class CachedAyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val persianText: String,
    val edition: String = "seed"
)

@Entity(
    tableName = "favorite_ayahs",
    primaryKeys = ["profileId", "surahNumber", "ayahNumber"]
)
data class FavoriteAyahEntity(
    val profileId: Long = 1L,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val persianText: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "voice_recordings")
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long = 1L,
    val surahNumber: Int,
    val ayahNumber: Int,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long = 1L,
    val modeName: String,
    val score: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val activeProfileId: Long = 1L,
    val kidName: String = "قهرمان قرآن",
    val totalPoints: Int = 0,
    val bonusStars: Int = 0,
    val totalRepeatsCompleted: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDayKey: String = "",
    val lastSurahNumber: Int = 114,
    val selectedReciterId: String = "husary_muallim",
    val showTranslation: Boolean = true,
    val fontSizeScale: Float = 1.0f,
    val dailyGoalMinutes: Int = 10,
    val darkThemeEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val repeatPauseEnabled: Boolean = false
)
