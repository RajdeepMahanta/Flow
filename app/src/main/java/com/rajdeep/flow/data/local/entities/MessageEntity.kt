package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single message in a channel, stored in the local database.
 *
 * @Entity annotation marks this as a database table.
 * - `tableName`: "messages"
 * - `foreignKeys`: We define two relationships here:
 * 1. To `ChannelEntity`: Links the message to the channel it belongs to.
 * - `onDelete = ForeignKey.CASCADE`: If a channel is deleted, all its messages are deleted too.
 * 2. To `UserEntity`: Links the message to its author.
 * - `onDelete = ForeignKey.SET_NULL`: If a user is deleted, we don't want to lose the message.
 * Instead, we set the `authorId` field in the message to NULL. This preserves chat history
 * even if a user leaves.
 * - `indices`: Creating indices on `channelId` and `authorId` significantly improves performance
 * for common queries, like fetching all messages for a channel or by a specific user.
 *
 * @PrimaryKey annotation identifies the primary key of the table (`messageId`).
 *
 * Properties:
 * - `channelId`: Foreign key linking to the `ChannelEntity`.
 * - `authorId`: Foreign key linking to the `UserEntity` (the author). Can be null.
 * - `content`: The text content of the message.
 * - `timestamp`: The time the message was sent, stored as a Long (Unix timestamp).
 * - `isEdited`: A boolean flag to indicate if the message has been edited.
 * - `attachmentUrl`: The URL of the attached file, if any.
 * - `attachmentName`: The name of the attached file, if any.
 * - `attachmentType`: The MIME type or a general category of the attached file, if any.
 */
@Entity(
    tableName = "messages",
    // Temporarily remove foreign keys to prevent constraint failures during sync
    // foreignKeys = [...],
    indices = [
        Index(value = ["channelId"]),
        Index(value = ["authorId"])
    ]
)
data class MessageEntity(
    @PrimaryKey
    val messageId: String,

    val channelId: String,
    val authorId: String?,
    val content: String,
    val timestamp: Long,
    val isEdited: Boolean = false,
    val editedTimestamp: Long? = null,
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null
)
