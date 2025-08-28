package com.rajdeep.flow.data.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface NotificationApiService {

    @POST("send-server-notification")
    suspend fun sendServerNotification(
        @Body request: ServerNotificationRequest
    ): Response<NotificationResponse>

    @POST("send-channel-notification")
    suspend fun sendChannelNotification(
        @Body request: ChannelNotificationRequest
    ): Response<NotificationResponse>

    @POST("send-notification")
    suspend fun sendGeneralNotification(
        @Body request: GeneralNotificationRequest
    ): Response<NotificationResponse>

    @POST("test-notification")
    suspend fun sendTestNotification(
        @Body request: TestNotificationRequest
    ): Response<NotificationResponse>
}

data class ServerNotificationRequest(
    val targetUserIds: List<String>,
    val type: String,
    val serverId: String,
    val serverName: String,
    val username: String? = null
)

data class ChannelNotificationRequest(
    val targetUserIds: List<String>,
    val type: String,
    val channelId: String,
    val channelName: String,
    val channelType: String,
    val serverId: String,
    val serverName: String,
    val username: String? = null
)

data class GeneralNotificationRequest(
    val userIds: List<String>,
    val title: String,
    val message: String,
    val type: String,
    val data: Map<String, String> = emptyMap()
)

data class TestNotificationRequest(
    val token: String,
    val title: String,
    val message: String
)

data class NotificationResponse(
    val success: Boolean,
    val successCount: Int? = null,
    val failureCount: Int? = null,
    val sentTo: Int? = null,
    val message: String? = null,
    val error: String? = null
)
