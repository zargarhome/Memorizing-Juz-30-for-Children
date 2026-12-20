package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {

    // Kid Profiles
    @Query("SELECT * FROM kid_profiles ORDER BY id ASC")
    fun observeAllProfiles(): Flow<List<KidProfileEntity>>

    @Query("SELECT * FROM kid_profiles ORDER BY id ASC")
    suspend fun getAllProfiles(): List<KidProfileEntity>

    @Query("SELECT * FROM kid_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfile(profileId: Long): KidProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: KidProfileEntity): Long

    @Query("DELETE FROM kid_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Long)

    // Progress (scoped per profile)
    @Query("SELECT * FROM surah_progress WHERE profileId = :profileId")
    fun observeProgressForProfile(profileId: Long): Flow<List<SurahProgressEntity>>

    @Query("SELECT * FROM surah_progress WHERE profileId = :profileId AND surahNumber = :surahNumber LIMIT 1")
    suspend fun getProgress(profileId: Long, surahNumber: Int): SurahProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: SurahProgressEntity)

    // Cached Ayahs
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsForSurah(surahNumber: Int): Flow<List<CachedAyahEntity>>

    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getAyahsForSurah(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    // Favorite Ayahs (scoped per profile)
    @Query("SELECT * FROM favorite_ayahs WHERE profileId = :profileId ORDER BY savedAt DESC")
    fun observeFavoritesForProfile(profileId: Long): Flow<List<FavoriteAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteAyahEntity)

    @Query("DELETE FROM favorite_ayahs WHERE profileId = :profileId AND surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun deleteFavorite(profileId: Long, surahNumber: Int, ayahNumber: Int)

    // Voice Recordings (scoped per profile)
    @Query("SELECT * FROM voice_recordings WHERE profileId = :profileId ORDER BY createdAt DESC")
    fun observeRecordingsForProfile(profileId: Long): Flow<List<RecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(recording: RecordingEntity): Long

    @Query("DELETE FROM voice_recordings WHERE id = :id")
    suspend fun deleteRecordingById(id: Long)

    // Quiz Results (scoped per profile)
    @Query("SELECT * FROM quiz_results WHERE profileId = :profileId ORDER BY completedAt DESC")
    fun observeQuizResultsForProfile(profileId: Long): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    // Global Settings / UserStats
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun observeUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStats(stats: UserStatsEntity)
}
