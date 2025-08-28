package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attachments",
    foreignKeys = [
        ForeignKey(
            entity = MessageEntity::class,
            parentColumns = ["messageId"],
            childColumns = ["messageId"],
            onDelete = ForeignKey.CASCADE // If a message is deleted, its attachments are also deleted
        )
    ],
    indices = [Index(value = ["messageId"])]
)
data class AttachmentEntity(
    @PrimaryKey
    val attachmentId: String,    // Unique identifier for the attachment

    val messageId: String,       // Foreign key to the MessageEntity

    val url: String,             // URL of the attachment
    val type: String,            // Type of attachment (e.g., "image/jpeg", "video/mp4", "application/pdf")
    val fileName: String?,       // Original name of the file, if available
    val fileSize: Long?          // Size of the file in bytes, if available
)
