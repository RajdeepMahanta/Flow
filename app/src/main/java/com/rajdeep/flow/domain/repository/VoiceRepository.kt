package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.VoiceSession

interface VoiceRepository {
    suspend fun joinVoiceChannel(channelId: String, userId: String): VoiceSession?
    // Add other voice-related functions here, e.g.:
    // suspend fun leaveVoiceChannel(sessionId: String, userId: String)
    // fun getVoiceSessionUpdates(channelId: String): Flow<VoiceSession>
}
