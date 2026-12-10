package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Query("UPDATE users SET avatarUri = :uri WHERE id = :userId")
    suspend fun updateAvatar(userId: String, uri: String?)

    @Query("UPDATE users SET displayName = :displayName WHERE id = :userId")
    suspend fun updateDisplayName(userId: String, displayName: String)

    @Query("UPDATE users SET city = :city, latitude = :lat, longitude = :lon WHERE id = :userId")
    suspend fun updateLocation(userId: String, city: String, lat: Double, lon: Double)
}

@Dao
interface PrayerStreakDao {
    @Query("SELECT * FROM prayer_streaks WHERE userId = :userId AND dateIso = :dateIso")
    fun observeForDate(userId: String, dateIso: String): Flow<List<PrayerStreakEntity>>

    @Query("SELECT * FROM prayer_streaks WHERE userId = :userId ORDER BY dateIso DESC, completedAtMillis DESC")
    fun observeAllForUser(userId: String): Flow<List<PrayerStreakEntity>>

    @Query("SELECT * FROM prayer_streaks WHERE userId = :userId")
    suspend fun getAllForUserOnce(userId: String): List<PrayerStreakEntity>

    @Query("SELECT COUNT(*) FROM prayer_streaks WHERE userId = :userId")
    fun observeTotalCount(userId: String): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM prayer_streaks WHERE userId = :userId AND dateIso = :dateIso AND prayerName = :prayerName)")
    suspend fun exists(userId: String, dateIso: String, prayerName: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entry: PrayerStreakEntity): Long

    @Query("SELECT * FROM prayer_streaks WHERE userId = :userId AND dateIso >= :startDateIso AND dateIso <= :endDateIso")
    fun observeRange(userId: String, startDateIso: String, endDateIso: String): Flow<List<PrayerStreakEntity>>
}

@Dao
interface WorshipDao {
    @Query("SELECT * FROM worship_logs WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeLogs(userId: String): Flow<List<WorshipLogEntity>>

    @Query("SELECT * FROM worship_logs WHERE userId = :userId")
    suspend fun getLogsOnce(userId: String): List<WorshipLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: WorshipLogEntity)

    @Query("DELETE FROM worship_logs WHERE id = :id AND userId = :userId")
    suspend fun deleteLog(id: Long, userId: String)

    @Query("SELECT * FROM worship_targets WHERE userId = :userId ORDER BY id DESC")
    fun observeTargets(userId: String): Flow<List<WorshipTargetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: WorshipTargetEntity)

    @Query("UPDATE worship_targets SET currentCount = :count WHERE id = :id AND userId = :userId")
    suspend fun updateTargetProgress(id: Long, userId: String, count: Int)

    @Query("DELETE FROM worship_targets WHERE id = :id AND userId = :userId")
    suspend fun deleteTarget(id: Long, userId: String)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeAll(userId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE userId = :userId AND type = :type ORDER BY createdAtMillis DESC")
    fun observeByType(userId: String, type: String): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE userId = :userId")
    suspend fun getAllOnce(userId: String): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE userId = :userId AND type = :type AND refId = :refId")
    suspend fun delete(userId: String, type: String, refId: String)

    @Query("SELECT * FROM last_read_quran WHERE userId = :userId LIMIT 1")
    fun observeLastRead(userId: String): Flow<LastReadQuranEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLastRead(entity: LastReadQuranEntity)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_history WHERE userId = :userId ORDER BY completedAtMillis DESC LIMIT 50")
    fun observeHistory(userId: String): Flow<List<TasbihHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: TasbihHistoryEntity)
}

@Dao
interface QuranCacheDao {
    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSurah(entity: CachedSurahEntity)
}
