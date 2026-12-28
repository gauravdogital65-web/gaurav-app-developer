package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.MessageEntity
import com.example.data.model.ProfileEntity
import com.example.data.model.SafetyReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MilapDao {
    @Query("SELECT * FROM profiles WHERE isBlocked = 0 ORDER BY distanceKm ASC")
    fun observeActiveProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE isBlocked = 0 AND isMatch = 1 ORDER BY matchedAt DESC")
    fun observeMatches(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE isBlocked = 0 AND isIncomingRequest = 1 AND isMatch = 0 ORDER BY distanceKm ASC")
    fun observeIncomingRequests(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE isBlocked = 1 ORDER BY name ASC")
    fun observeBlockedProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :profileId LIMIT 1")
    fun observeProfileById(profileId: String): Flow<ProfileEntity?>

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<ProfileEntity>)

    @Query("UPDATE profiles SET swipeAction = :action, isMatch = :isMatch, matchedAt = :matchedAt WHERE id = :profileId")
    suspend fun updateSwipe(profileId: String, action: String, isMatch: Boolean, matchedAt: Long)

    @Query("UPDATE profiles SET swipeAction = 'NONE' WHERE isMatch = 0 AND isBlocked = 0")
    suspend fun resetDiscoveryDeck()

    @Query("UPDATE profiles SET isMatch = 1, isIncomingRequest = 0, swipeAction = 'LIKED', matchedAt = :matchedAt WHERE id = :profileId")
    suspend fun acceptRequest(profileId: String, matchedAt: Long)

    @Query("UPDATE profiles SET isIncomingRequest = 0, swipeAction = 'PASSED' WHERE id = :profileId")
    suspend fun declineRequest(profileId: String)

    @Query("UPDATE profiles SET isBlocked = :blocked, isMatch = CASE WHEN :blocked = 1 THEN 0 ELSE isMatch END WHERE id = :profileId")
    suspend fun setBlocked(profileId: String, blocked: Boolean)

    @Query("SELECT * FROM messages WHERE profileId = :profileId ORDER BY timestamp ASC")
    fun observeMessagesForProfile(profileId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun observeAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: SafetyReportEntity)

    @Query("SELECT * FROM safety_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<SafetyReportEntity>>
}
