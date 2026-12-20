package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        KidProfileEntity::class,
        SurahProgressEntity::class,
        CachedAyahEntity::class,
        FavoriteAyahEntity::class,
        RecordingEntity::class,
        QuizResultEntity::class,
        UserStatsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_stats ADD COLUMN playbackSpeed REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE user_stats ADD COLUMN repeatPauseEnabled INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS kid_profiles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        avatarHex INTEGER NOT NULL,
                        totalPoints INTEGER NOT NULL,
                        bonusStars INTEGER NOT NULL,
                        totalRepeatsCompleted INTEGER NOT NULL,
                        streakDays INTEGER NOT NULL,
                        lastActiveDayKey TEXT NOT NULL,
                        lastSurahNumber INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS favorite_ayahs (
                        profileId INTEGER NOT NULL,
                        surahNumber INTEGER NOT NULL,
                        ayahNumber INTEGER NOT NULL,
                        arabicText TEXT NOT NULL,
                        persianText TEXT NOT NULL,
                        savedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, surahNumber, ayahNumber)
                    )"""
                )
                db.execSQL("ALTER TABLE user_stats ADD COLUMN activeProfileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE voice_recordings ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE quiz_results ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")

                // Recreate surah_progress with composite PK (profileId, surahNumber)
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS surah_progress_new (
                        profileId INTEGER NOT NULL,
                        surahNumber INTEGER NOT NULL,
                        isMemorized INTEGER NOT NULL,
                        practicedAyahsCsv TEXT NOT NULL,
                        starsEarned INTEGER NOT NULL,
                        listenCount INTEGER NOT NULL,
                        lastPracticedAt INTEGER NOT NULL,
                        PRIMARY KEY(profileId, surahNumber)
                    )"""
                )
                db.execSQL(
                    """INSERT INTO surah_progress_new (profileId, surahNumber, isMemorized, practicedAyahsCsv, starsEarned, listenCount, lastPracticedAt)
                       SELECT 1, surahNumber, isMemorized, practicedAyahsCsv, starsEarned, listenCount, lastPracticedAt FROM surah_progress"""
                )
                db.execSQL("DROP TABLE surah_progress")
                db.execSQL("ALTER TABLE surah_progress_new RENAME TO surah_progress")

                // Seed Profile #1 from existing user_stats if present
                db.execSQL(
                    """INSERT OR IGNORE INTO kid_profiles (id, name, avatarHex, totalPoints, bonusStars, totalRepeatsCompleted, streakDays, lastActiveDayKey, lastSurahNumber, createdAt)
                       SELECT 1, kidName, ${0xFF0D9488}, totalPoints, bonusStars, totalRepeatsCompleted, streakDays, lastActiveDayKey, lastSurahNumber, ${System.currentTimeMillis()}
                       FROM user_stats WHERE id = 1"""
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hafez_koochooloo.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
