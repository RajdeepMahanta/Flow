package com.rajdeep.flow.data.remote.dto

import com.google.firebase.firestore.PropertyName
import java.util.Date

/**
 * Data Transfer Object for Notification.
 * This class is used to serialize/deserialize notification data to/from Firestore.
 */
data class NotificationDto(
    @PropertyName("notification_id")
    var notificationId: String = "",

    @PropertyName("type")
    var type: String = "",

    @PropertyName("title")
    var title: String = "",

    @PropertyName("message")
    var message: String = "",

    @PropertyName("timestamp")
    var timestamp: Date? = null,

    @get:PropertyName("is_read")
    @set:PropertyName("is_read")
    var isRead: Boolean = false,

    @PropertyName("related_entity_id")
    var relatedEntityId: String = "",

    @PropertyName("related_entity_name")
    var relatedEntityName: String = "",

    @PropertyName("user_id")
    var userId: String? = null,

    @PropertyName("username")
    var username: String? = null,

    @PropertyName("channel_type")
    var channelType: String? = null,

    @PropertyName("created_at")
    var createdAt: Date? = null
)
