package com.rajdeep.flow.domain.model

import java.util.Date

/**
 * Represents a Message in the domain layer.
 *
 * This is a "rich" domain model because it contains the full `User` object for the author,
 * not just an authorId. This makes it easy for the UI to display message information
 * without needing to perform a separate lookup for the author's details.
 *
 * @param messageId The unique identifier for the message.
 * @param channelId The ID of the channel this message belongs to.
 * @param author The User object representing the sender. This can be null if the user's
 * account was deleted but their messages were preserved.
 * @param content The text content of the message.
 * @param timestamp A Date object representing when the message was sent.
 * @param isEdited A boolean flag indicating if the message has been modified.
 * @param editedTimestamp A Date object representing when the message was last edited (null if never edited).
 * @param attachmentUrl The URL of the attached file, if any.
 * @param attachmentName The name of the attached file, if any.
 * @param attachmentType The MIME type or a general category of the attached file (e.g., "image", "video", "document"), if any.
 */
data class Message(
    val messageId: String,
    val channelId: String,
    val author: User?,
    val content: String,
    val timestamp: Date,
    val isEdited: Boolean,
    val editedTimestamp: Date? = null,
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null
)
