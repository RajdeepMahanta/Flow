package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for handling a user leaving a server.
 *
 * This class encapsulates the specific business logic required for a user to leave
 * a server, such as validating the inputs before making the repository call.
 */
class LeaveServerUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {

    /**
     * Executes the business logic for leaving a server.
     *
     * @param serverId The ID of the server to leave.
     * @param userId The ID of the user who is leaving.
     * @return A boolean indicating if the operation was successful.
     */
    suspend operator fun invoke(serverId: String, userId: String): Boolean {
        android.util.Log.d("LeaveServerUseCase", "🚀 LEAVE SERVER OPERATION STARTED")
        android.util.Log.d("LeaveServerUseCase", "📋 Server ID: $serverId")
        android.util.Log.d("LeaveServerUseCase", "👤 User ID: $userId")

        // Business logic: Ensure inputs are not blank.
        if (serverId.isBlank() || userId.isBlank()) {
            android.util.Log.e("LeaveServerUseCase", "❌ Invalid inputs - serverId or userId is blank")
            return false
        }

        // Get server info BEFORE leaving (for notification)
        var serverName = "Unknown Server"
        var username: String? = null
        val memberIds = mutableListOf<String>()

        android.util.Log.d("LeaveServerUseCase", "📊 Getting server info and username before leaving...")
        try {
            // Get username of the user who is leaving
            val user = userRepository.getUser(userId).firstOrNull()
            username = user?.username
            android.util.Log.d("LeaveServerUseCase", "👤 Username: $username")

            // Get server name directly by server ID (more reliable than getUserServers)
            val server = serverRepository.getServerById(serverId)
            if (server != null) {
                serverName = server.name
                android.util.Log.d("LeaveServerUseCase", "📊 Server name: $serverName")
            } else {
                android.util.Log.w("LeaveServerUseCase", "⚠️ Could not find server with ID: $serverId")
            }

            // Get member IDs for notifications before leaving
            val serverMembers = serverRepository.getServerMembers(serverId)
            val members = serverMembers.firstOrNull()
            if (members != null) {
                memberIds.addAll(members.mapNotNull { it["user_id"] as? String })
                android.util.Log.d("LeaveServerUseCase", "📊 Found ${memberIds.size} members to notify: $memberIds")
            }
        } catch (e: Exception) {
            android.util.Log.w("LeaveServerUseCase", "Failed to get server info for notification: ${e.message}")
        }

        android.util.Log.d("LeaveServerUseCase", "🔄 Executing leave server operation...")
        // Call the repository to remove the user from the server's members collection
        val success = serverRepository.leaveServer(serverId, userId)

        if (success) {
            android.util.Log.d("LeaveServerUseCase", "✅ Server leave successful - creating notifications")
            // Create notification for server leave
            try {
                val targetUsers = memberIds.filter { it != userId }
                android.util.Log.d("LeaveServerUseCase", "📬 Creating notifications for ${targetUsers.size} users: $targetUsers")

                if (targetUsers.isNotEmpty()) {
                    notificationRepository.createServerNotification(
                        type = NotificationType.SERVER_LEFT,
                        serverId = serverId,
                        serverName = serverName,
                        userId = userId,
                        username = username, // Now passing the actual username instead of null
                        targetUserIds = targetUsers
                    )
                    android.util.Log.d("LeaveServerUseCase", "🎉 Server leave notification creation completed")
                } else {
                    android.util.Log.w("LeaveServerUseCase", "⚠️ No other members found to notify")
                }
            } catch (e: Exception) {
                android.util.Log.w("LeaveServerUseCase", "❌ Failed to create server leave notification: ${e.message}", e)
                // Don't fail the entire operation if notification creation fails
            }
        } else {
            android.util.Log.e("LeaveServerUseCase", "❌ Server leave failed")
        }

        android.util.Log.d("LeaveServerUseCase", "🏁 LEAVE SERVER OPERATION COMPLETED - Success: $success")
        return success
    }
}
