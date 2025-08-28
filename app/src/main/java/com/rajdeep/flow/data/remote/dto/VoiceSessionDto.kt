package com.rajdeep.flow.data.remote.dto

/**
 * Data Transfer Object (DTO) for voice session data from Firestore.
 *
 * This class represents the state of a voice channel. A document of this type would
 * likely be created in a specific collection (e.g., "voice_sessions") when a voice
 * call starts and deleted when it ends.
 *
 * It holds a map of participants, where the key is the user's ID and the value is
 * another object or map containing their state (e.g., muted, deafened).
 */
data class VoiceSessionDto(
    val sessionId: String = "",
    val channelId: String = "",
    val participants: Map<String, ParticipantStateDto> = emptyMap()
)

/**
 * Represents the state of a single participant in a voice session.
 */
data class ParticipantStateDto(
    val userId: String = "",
    val isMuted: Boolean = false,
    val isDeafened: Boolean = false,
    val isSpeaking: Boolean = false
)
