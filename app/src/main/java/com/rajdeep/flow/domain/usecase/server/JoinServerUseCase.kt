package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * A use case for handling a user joining a server by server name.
 *
 * This class encapsulates the specific business logic required for a user to join
 * a server, such as validating the server name and checking membership.
 */
class JoinServerUseCase @Inject constructor(
    private val serverRepository: ServerRepository,
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {

    /**
     * Executes the business logic for joining a server by name.
     *
     * @param serverName The name of the server to join.
     * @param userId The ID of the user who is joining.
     * @return A Result indicating success with the server, or failure with an error message.
     */
    suspend operator fun invoke(serverName: String, userId: String): Result<Server> {
        android.util.Log.d("JoinServerUseCase", "🚀 JOIN SERVER OPERATION STARTED")
        android.util.Log.d("JoinServerUseCase", "📋 Server Name: $serverName")
        android.util.Log.d("JoinServerUseCase", "👤 User ID: $userId")

        // Business logic: Ensure the serverName is not blank.
        if (serverName.isBlank()) {
            android.util.Log.e("JoinServerUseCase", "❌ Server name is blank")
            return Result.failure(Exception("Server name cannot be empty"))
        }

        // Find the server by name
        android.util.Log.d("JoinServerUseCase", "🔍 Finding server by name...")
        val serverResult = serverRepository.findServerByName(serverName)
        if (serverResult.isFailure) {
            android.util.Log.e("JoinServerUseCase", "❌ Server not found")
            return Result.failure(Exception("Server not found"))
        }

        val server = serverResult.getOrNull()
        if (server == null) {
            android.util.Log.e("JoinServerUseCase", "❌ Server is null")
            return Result.failure(Exception("Server with name '$serverName' does not exist"))
        }

        android.util.Log.d("JoinServerUseCase", "✅ Found server: ${server.name} (ID: ${server.serverId})")

        // Check if user is already a member
        android.util.Log.d("JoinServerUseCase", "🔍 Checking if user is already a member...")
        val isAlreadyMember = serverRepository.isUserMemberOfServer(server.serverId, userId)
        if (isAlreadyMember) {
            android.util.Log.e("JoinServerUseCase", "❌ User is already a member")
            return Result.failure(Exception("You are already a member of this server"))
        }

        // Add user to the server
        android.util.Log.d("JoinServerUseCase", "🔄 Adding user to server...")
        val addMemberResult = serverRepository.addMemberToServer(server.serverId, userId)
        if (addMemberResult.isFailure) {
            android.util.Log.e("JoinServerUseCase", "❌ Failed to add user to server")
            return Result.failure(Exception("Failed to join server: ${addMemberResult.exceptionOrNull()?.message}"))
        }

        android.util.Log.d("JoinServerUseCase", "✅ Successfully added user to server")

        // Create notification for server join
        android.util.Log.d("JoinServerUseCase", "📬 Creating join notifications...")
        try {
            // Get username of the user who is joining
            val user = userRepository.getUser(userId).firstOrNull()
            val username = user?.username
            android.util.Log.d("JoinServerUseCase", "👤 Username: $username")

            // Get all server members to notify them - use firstOrNull() to properly wait for data
            val members = serverRepository.getServerMembers(server.serverId).firstOrNull()
            val memberIds = mutableListOf<String>()

            members?.let { memberList ->
                memberIds.addAll(memberList.mapNotNull { it["user_id"] as? String })
            }
            android.util.Log.d("JoinServerUseCase", "📊 Found ${memberIds.size} total members: $memberIds")

            val targetUsers = memberIds.filter { it != userId }
            android.util.Log.d("JoinServerUseCase", "📬 Creating notifications for ${targetUsers.size} users: $targetUsers")

            if (targetUsers.isNotEmpty()) {
                notificationRepository.createServerNotification(
                    type = NotificationType.SERVER_JOINED,
                    serverId = server.serverId,
                    serverName = server.name,
                    userId = userId,
                    username = username, // Now passing the actual username instead of null
                    targetUserIds = targetUsers
                )
                android.util.Log.d("JoinServerUseCase", "🎉 Server join notification creation completed")
            } else {
                android.util.Log.w("JoinServerUseCase", "⚠️ No other members found to notify")
            }
        } catch (e: Exception) {
            android.util.Log.w("JoinServerUseCase", "❌ Failed to create server join notification: ${e.message}", e)
            // Don't fail the entire operation if notification creation fails
        }

        android.util.Log.d("JoinServerUseCase", "🏁 JOIN SERVER OPERATION COMPLETED - Success")
        return Result.success(server)
    }
}
