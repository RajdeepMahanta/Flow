package com.rajdeep.flow.domain.model

/**
 * Represents a file attachment in the domain layer.
 *
 * This is a clean data class that represents a file attached to a message.
 * It is decoupled from any data source implementation details.
 *
 * @param attachmentId The unique identifier for this attachment.
 * @param messageId The ID of the message this attachment belongs to.
 * @param url The public download URL of the file.
 * @param fileName The original name of the file (e.g., "screenshot.png").
 * @param fileType The type of file, typically a MIME type (e.g., "image/png", "application/pdf").
 * @param fileSize The size of the file in bytes.
 */
data class Attachment(
    val attachmentId: String,
    val messageId: String,
    val url: String,
    val fileName: String,
    val fileType: String,
    val fileSize: Long
)
