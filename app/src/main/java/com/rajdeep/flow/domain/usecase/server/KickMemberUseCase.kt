package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * Use case for kicking a member from a server.
 * This can only be performed by the server owner.
 */
class KickMemberUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {
    /**
     * Kicks a member from a server.
     *
     * @param serverId The ID of the server to kick the member from
     * @param memberUserId The ID of the member to be kicked
     * @param ownerUserId The ID of the user attempting to kick (must be the server owner)
     * @return True if the member was kicked successfully, false otherwise
     */
    suspend operator fun invoke(serverId: String, memberUserId: String, ownerUserId: String): Boolean {
        android.util.Log.d("KickMemberUseCase", "🚀 KICK MEMBER OPERATION STARTED")
        android.util.Log.d("KickMemberUseCase", "📋 Server ID: $serverId")
        android.util.Log.d("KickMemberUseCase", "👤 Member to kick: $memberUserId")
        android.util.Log.d("KickMemberUseCase", "👑 Owner ID: $ownerUserId")

        // Get server members and info before kicking (for notification)
        var serverName = "Unknown Server"
        var kickedUsername: String? = null
        val memberIds = mutableListOf<String>()

        android.util.Log.d("KickMemberUseCase", "📊 Getting server info and username before kicking...")
        try {
            // Get username of the member being kicked
            val kickedUser = userRepository.getUser(memberUserId).firstOrNull()
            kickedUsername = kickedUser?.username
            android.util.Log.d("KickMemberUseCase", "👤 Kicked member username: $kickedUsername")

            // Get server name before kicking
            val allServers = serverRepository.getUserServers(ownerUserId)
            val servers = allServers.firstOrNull()
            android.util.Log.d("KickMemberUseCase", "📊 Found ${servers?.size ?: 0} servers for owner")

            if (servers != null) {
                val server = servers.find { it.serverId == serverId }
                if (server != null) {
                    serverName = server.name
                    android.util.Log.d("KickMemberUseCase", "📊 Server name: $serverName")
                }
            }

            // Get server members before kicking
            val members = serverRepository.getServerMembers(serverId).firstOrNull()
            if (members != null) {
                memberIds.addAll(members.mapNotNull { it["user_id"] as? String })
                android.util.Log.d("KickMemberUseCase", "📊 Found ${memberIds.size} members before kick: $memberIds")
            }
        } catch (e: Exception) {
            android.util.Log.w("KickMemberUseCase", "Failed to get server info: ${e.message}")
        }

        android.util.Log.d("KickMemberUseCase", "🔄 Executing kick member operation...")
        val success = serverRepository.kickMember(serverId, memberUserId, ownerUserId)

        if (success) {
            android.util.Log.d("KickMemberUseCase", "✅ Member kick successful - creating notifications")
            // Create notification for member being kicked
            try {
                // First, notify other members that someone was kicked (excluding the kicked member and owner)
                val otherMembers = memberIds.filter { it != memberUserId && it != ownerUserId }
                android.util.Log.d("KickMemberUseCase", "📬 Creating notifications for other ${otherMembers.size} members: $otherMembers")

                if (otherMembers.isNotEmpty()) {
                    notificationRepository.createServerNotification(
                        type = NotificationType.MEMBER_KICKED,
                        serverId = serverId,
                        serverName = serverName,
                        userId = memberUserId,
                        username = kickedUsername, // Now passing the actual username instead of null
                        targetUserIds = otherMembers
                    )
                    android.util.Log.d("KickMemberUseCase", "✅ Notification sent to other members")
                }

                // Notify the kicked member separately (with different message type)
                notificationRepository.createServerNotification(
                    type = NotificationType.MEMBER_KICKED,
                    serverId = serverId,
                    serverName = serverName,
                    userId = memberUserId,
                    username = kickedUsername, // Also passing the actual username here
                    targetUserIds = listOf(memberUserId)
                )

                android.util.Log.d("KickMemberUseCase", "🎉 Member kick notification creation completed")
            } catch (e: Exception) {
                android.util.Log.w("KickMemberUseCase", "❌ Failed to create member kick notification: ${e.message}", e)
                // Don't fail the entire operation if notification creation fails
            }
        } else {
            android.util.Log.e("KickMemberUseCase", "❌ Member kick failed")
        }

        android.util.Log.d("KickMemberUseCase", "🏁 KICK MEMBER OPERATION COMPLETED - Success: $success")
        return success
    }
}
