package com.rajdeep.flow.data.remote.dto

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Data Transfer Object (DTO) for message data from Firestore.
 *
 * This class represents the structure of a message document, which would typically be
 * stored in a "messages" sub-collection under a channel document in Firestore.
 *
 * @ServerTimestamp annotation is a powerful feature of Firestore. When a MessageDto object
 * is sent to Firestore, if the `timestamp` field is null, Firestore will automatically
 * replace it with the current server time. This ensures accurate and consistent timestamps
 * across all clients, regardless of their local clock time.
 *
 * The `timestamp` is of type `Date?` to accommodate this feature.
 */
data class MessageDto(
    val messageId: String = "",
    val authorId: String = "",
    val content: String = "",
    @ServerTimestamp
    val timestamp: Date? = null,
    val edited: Boolean = false, // Changed from isEdited to edited to match Firebase field
    val editedTimestamp: Date? = null,
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null
)
