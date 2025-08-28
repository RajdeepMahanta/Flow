package com.rajdeep.flow.domain.model

/**
 * Represents the state of an active voice session in a channel.
 *
 * @param channelId The ID of the channel this voice session belongs to.
 * @param participants The list of participants currently in the voice session.
 */
data class VoiceSession(
    val channelId: String, // Added channelId for context, might be useful
    val participants: List<VoiceParticipant>
)
