package com.rajdeep.flow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajdeep.flow.data.local.entities.VoiceSessionEntity

@Dao
interface VoiceSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateVoiceSession(voiceSession: VoiceSessionEntity)

    @Query("SELECT * FROM voice_sessions WHERE sessionId = :sessionId")
    suspend fun getVoiceSessionById(sessionId: String): VoiceSessionEntity?

    @Query("SELECT * FROM voice_sessions WHERE channelId = :channelId AND isActive = 1")
    suspend fun getActiveVoiceSessionsForChannel(channelId: String): List<VoiceSessionEntity>

    // Example: Query to update a session to inactive
    @Query("UPDATE voice_sessions SET isActive = 0, endTime = :endTime WHERE sessionId = :sessionId")
    suspend fun endVoiceSession(sessionId: String, endTime: Long)

    // Add other necessary queries (e.g., to get all sessions for a channel regardless of active state)
}
