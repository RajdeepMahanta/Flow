package com.rajdeep.flow.data.remote.dto

/**
 * Data Transfer Object (DTO) for channel data from Firestore.
 *
 * This class represents the structure of a channel document. In Firestore, this would
 * typically be a document within a "channels" sub-collection inside a server document.
 *
 * As with other DTOs for Firestore, a no-argument public constructor is required for
 * automatic data mapping, which is achieved by providing default values for all properties.
 */
data class ChannelDto(
    val channelId: String = "",
    val name: String = "",
    val type: String = "TEXT", // Can be "TEXT" or "VOICE"
    val topic: String? = null
)
