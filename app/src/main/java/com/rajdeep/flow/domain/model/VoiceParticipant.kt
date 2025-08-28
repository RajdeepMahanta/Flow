package com.rajdeep.flow.domain.model

/**
 * Represents a participant in a voice channel.
 *
 * @param id The unique ID of the participant (usually matches their User ID).
 * @param username The display name of the participant.
 * @param isMuted Whether the participant is currently muted (can be self-mute or server-mute).
 * @param isDeafened Whether the participant is currently deafened.
 * @param isSpeaking Whether the participant is currently speaking.
 * @param avatarUrl Optional URL to the participant's avatar.
 */
data class VoiceParticipant(
    val id: String,
    val username: String,
    // These states might be managed more dynamically based on real-time updates
    // For initial join, they can be defaults.
    var isMuted: Boolean = false, 
    var isDeafened: Boolean = false,
    var isSpeaking: Boolean = false, // Added isSpeaking field
    val avatarUrl: String? = null 
)
