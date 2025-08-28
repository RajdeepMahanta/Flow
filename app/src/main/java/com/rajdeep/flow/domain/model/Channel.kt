package com.rajdeep.flow.domain.model

/**
 * Represents a Channel in the domain layer.
 *
 * This is a clean data class that represents the core business object of a "Channel".
 * It is decoupled from any data source implementation details. The UI and Use Case
 * layers will work directly with this model.
 *
 * @param channelId The unique identifier for the channel.
 * @param serverId The ID of the server this channel belongs to.
 * @param name The display name of the channel (e.g., "#general").
 * @param type The type of channel, typically "TEXT" or "VOICE".
 * @param topic An optional description or topic for the channel.
 */
data class Channel(
    val channelId: String,
    val serverId: String,
    val name: String,
    val type: String,
    val topic: String?
)
