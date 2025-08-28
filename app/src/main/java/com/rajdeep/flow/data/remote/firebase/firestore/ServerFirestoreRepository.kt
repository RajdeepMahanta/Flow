package com.rajdeep.flow.data.remote.firebase.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import com.rajdeep.flow.data.remote.dto.ServerDto
import com.rajdeep.flow.data.remote.firebase.storage.FirebaseStorageManager
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerFirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storageManager: FirebaseStorageManager
) {

    private val serversCollection = firestore.collection("servers")

    suspend fun createServer(serverDto: ServerDto): Result<String> {
        return try {
            // Firestore generates an ID if you use .add()
            val documentReference = serversCollection.add(serverDto).await()
            val generatedId = documentReference.id

            // Update the document to include the serverId in the data
            val serverWithId = serverDto.copy(serverId = generatedId)
            documentReference.set(serverWithId).await()

            Result.success(generatedId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Gets servers owned by the user
    fun getServersOwnedBy(userId: String): Flow<List<ServerDto>> = callbackFlow {
        val listenerRegistration = serversCollection
            .whereEqualTo("owner_id", userId)
            .orderBy("created_at") // Optional: order by creation time
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error) // Close the flow with an error
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val servers = snapshot.documents.mapNotNull { doc ->
                        // Manually set the serverId from the document ID
                        val server = doc.toObject<ServerDto>()
                        server?.serverId = doc.id // Important: Get ID from document
                        server
                    }
                    trySend(servers).isSuccess // Offer the new list to the Flow
                }
            }
        awaitClose { listenerRegistration.remove() } // Clean up the listener when the Flow is closed
    }

    /**
     * Renames a server in Firestore.
     *
     * @param serverId The ID of the server to rename.
     * @param newServerName The new name for the server.
     * @return The updated ServerDto if successful, otherwise null.
     */
    suspend fun renameServer(serverId: String, newServerName: String): ServerDto? {
        return try {
            val serverRef = serversCollection.document(serverId)

            // First, get the current server data to preserve other fields
            val currentServerSnapshot = serverRef.get().await()
            val currentServer = currentServerSnapshot.toObject<ServerDto>()

            if (currentServer != null) {
                // Update only the name field and preserve the serverId
                val updatedServer = currentServer.copy(
                    name = newServerName,
                    serverId = serverId
                )
                serverRef.set(updatedServer).await()
                updatedServer
            } else {
                null
            }
        } catch (e: Exception) {
            // Log error
            null
        }
    }

    /**
     * Changes the icon of a server in Firestore.
     *
     * @param serverId The ID of the server to update.
     * @param newIconUrl The new icon URL for the server (null to remove icon).
     * @return The updated ServerDto if successful, otherwise null.
     */
    suspend fun changeServerIcon(serverId: String, newIconUrl: String?): ServerDto? {
        return try {
            val serverRef = serversCollection.document(serverId)

            // First, get the current server data to preserve other fields
            val currentServerSnapshot = serverRef.get().await()
            val currentServer = currentServerSnapshot.toObject<ServerDto>()

            if (currentServer != null) {
                // If there's an old icon and we're removing it (newIconUrl is null),
                // delete the old icon from Firebase Storage
                val currentIconUrl = currentServer.iconUrl
                if (currentIconUrl != null && newIconUrl == null) {
                    try {
                        storageManager.deleteFileByUrl(currentIconUrl)
                    } catch (e: Exception) {
                        // Log storage deletion error but don't fail the entire operation
                        android.util.Log.w("ServerFirestore", "Failed to delete old icon from storage: ${e.message}")
                    }
                }

                // Update only the iconUrl field and preserve the serverId
                val updatedServer = currentServer.copy(
                    iconUrl = newIconUrl,
                    serverId = serverId
                )
                serverRef.set(updatedServer).await()
                updatedServer
            } else {
                null
            }
        } catch (e: Exception) {
            // Log error
            android.util.Log.e("ServerFirestore", "Failed to change server icon: ${e.message}")
            null
        }
    }

    /**
     * Deletes a server from Firestore.
     * This will also delete all associated channels and their data.
     *
     * @param serverId The ID of the server to delete.
     * @return True if the server was deleted successfully, false otherwise.
     */
    suspend fun deleteServer(serverId: String): Boolean {
        return try {
            val serverRef = serversCollection.document(serverId)

            // First, get the current server data to delete associated files
            val currentServerSnapshot = serverRef.get().await()
            val currentServer = currentServerSnapshot.toObject(ServerDto::class.java)

            android.util.Log.d("ServerFirestore", "Starting deletion process for server: $serverId")

            // Delete server icon from storage if it exists
            currentServer?.iconUrl?.let { iconUrl ->
                try {
                    storageManager.deleteFileByUrl(iconUrl)
                } catch (e: Exception) {
                    android.util.Log.w("ServerFirestore", "Failed to delete server icon from storage: ${e.message}")
                }
            }

            // Delete all members in this server first
            val membersCollection = serverRef.collection("members")
            val membersSnapshot = membersCollection.get().await()

            android.util.Log.d("ServerFirestore", "Deleting ${membersSnapshot.documents.size} member documents")
            for (memberDoc in membersSnapshot.documents) {
                memberDoc.reference.delete().await()
            }

            // Delete all channels in this server
            val channelsCollection = serverRef.collection("channels")
            val channelsSnapshot = channelsCollection.get().await()

            android.util.Log.d("ServerFirestore", "Deleting ${channelsSnapshot.documents.size} channel documents")
            // Delete each channel document
            for (channelDoc in channelsSnapshot.documents) {
                channelDoc.reference.delete().await()
            }

            // Finally, delete the server document
            serverRef.delete().await()

            android.util.Log.d("ServerFirestore", "Successfully deleted server: $serverId")
            true
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to delete server: ${e.message}")
            false
        }
    }

    // TODO: Add methods for:
    // - Getting a specific server by ID
    // - Updating server details
    // - Deleting a server
    // - Adding/removing members to a server (more complex)
    // - Getting all servers a user is a member of (more complex)

    /**
     * Adds a member to a server by creating a member document in the server's members subcollection.
     *
     * @param serverId The ID of the server to add the member to
     * @param userId The ID of the user to add as a member
     * @param role The role of the member (default is "member", owner should be "owner")
     * @return Result indicating success or failure
     */
    suspend fun addMemberToServer(serverId: String, userId: String, role: String = "member"): Result<Unit> {
        return try {
            val memberData = mapOf(
                "user_id" to userId,
                "role" to role,
                "joined_at" to System.currentTimeMillis()
            )

            serversCollection
                .document(serverId)
                .collection("members")
                .document(userId)
                .set(memberData)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Removes a member from a server by deleting their document from the members subcollection.
     *
     * @param serverId The ID of the server to remove the member from
     * @param userId The ID of the user to be removed from the server
     * @return True if the member was removed successfully, false otherwise
     */
    suspend fun leaveServer(serverId: String, userId: String): Boolean {
        return try {
            serversCollection
                .document(serverId)
                .collection("members")
                .document(userId)
                .delete()
                .await()

            android.util.Log.d("ServerFirestore", "Successfully removed user $userId from server $serverId")
            true
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to remove user $userId from server $serverId: ${e.message}")
            false
        }
    }

    /**
     * Kicks a member from a server. This can only be done by the server owner.
     *
     * @param serverId The ID of the server to kick the member from
     * @param memberUserId The ID of the member to be kicked
     * @param ownerUserId The ID of the user attempting to kick (must be the server owner)
     * @return True if the member was kicked successfully, false otherwise
     */
    suspend fun kickMember(serverId: String, memberUserId: String, ownerUserId: String): Boolean {
        return try {
            // First, verify that the user attempting to kick is the server owner
            val serverDoc = serversCollection.document(serverId).get().await()
            val server = serverDoc.toObject<ServerDto>()

            if (server?.ownerId != ownerUserId) {
                android.util.Log.w("ServerFirestore", "User $ownerUserId is not the owner of server $serverId")
                return false
            }

            // Prevent owner from kicking themselves
            if (memberUserId == ownerUserId) {
                android.util.Log.w("ServerFirestore", "Owner cannot kick themselves from server $serverId")
                return false
            }

            // Remove the member from the server
            serversCollection
                .document(serverId)
                .collection("members")
                .document(memberUserId)
                .delete()
                .await()

            android.util.Log.d("ServerFirestore", "Successfully kicked user $memberUserId from server $serverId by owner $ownerUserId")
            true
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to kick user $memberUserId from server $serverId: ${e.message}")
            false
        }
    }

    /**
     * Gets all members of a server from the members subcollection.
     *
     * @param serverId The ID of the server to get members for
     * @return Flow of member data maps
     */
    fun getServerMembers(serverId: String): Flow<List<Map<String, Any>>> = callbackFlow {
        android.util.Log.d("ServerFirestore", "Setting up listener for server members: $serverId")

        val listenerRegistration = serversCollection
            .document(serverId)
            .collection("members")
            // Temporarily remove orderBy to avoid potential indexing issues
            // .orderBy("joined_at")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ServerFirestore", "Error getting server members: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    android.util.Log.d("ServerFirestore", "Members query returned ${snapshot.documents.size} documents for server: $serverId")

                    val members = snapshot.documents.mapNotNull { doc ->
                        android.util.Log.d("ServerFirestore", "Member document: ${doc.id}, data: ${doc.data}")
                        doc.data
                    }

                    android.util.Log.d("ServerFirestore", "Processed ${members.size} valid member documents")
                    trySend(members)
                } else {
                    android.util.Log.w("ServerFirestore", "Snapshot is null for server members: $serverId")
                    trySend(emptyList())
                }
            }

        awaitClose {
            android.util.Log.d("ServerFirestore", "Closing server members listener for: $serverId")
            listenerRegistration.remove()
        }
    }

    /**
     * Finds a server by its exact name.
     *
     * @param serverName The exact name of the server to find
     * @return ServerDto if found, null if not found
     */
    suspend fun findServerByName(serverName: String): ServerDto? {
        return try {
            val querySnapshot = serversCollection
                .whereEqualTo("name", serverName)
                .limit(1)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val document = querySnapshot.documents.first()
                val server = document.toObject<ServerDto>()
                server?.serverId = document.id
                server
            } else {
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to find server by name: ${e.message}")
            null
        }
    }

    /**
     * Checks if a user is already a member of a server.
     *
     * @param serverId The ID of the server to check
     * @param userId The ID of the user to check
     * @return True if the user is a member, false otherwise
     */
    suspend fun isUserMemberOfServer(serverId: String, userId: String): Boolean {
        return try {
            val memberDoc = serversCollection
                .document(serverId)
                .collection("members")
                .document(userId)
                .get()
                .await()

            memberDoc.exists()
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to check user membership: ${e.message}")
            false
        }
    }

    /**
     * Gets all servers where the user is either the owner or a member.
     * Combines owned servers with member servers.
     */
    fun getUserServers(userId: String): Flow<List<ServerDto>> = callbackFlow {
        val allServers = mutableMapOf<String, ServerDto>()
        val ownedServerIds = mutableSetOf<String>()
        val memberServerIds = mutableSetOf<String>()
        var ownedServersListener: com.google.firebase.firestore.ListenerRegistration? = null
        var memberServersListener: com.google.firebase.firestore.ListenerRegistration? = null

        fun sendCombinedServers() {
            // Only include servers that are either owned or where user is a member
            val validServerIds = ownedServerIds + memberServerIds
            val validServers = allServers.filterKeys { it in validServerIds }
            val sortedServers = validServers.values.sortedBy { it.createdAt }
            android.util.Log.d("ServerFirestore", "Sending ${sortedServers.size} total servers (${ownedServerIds.size} owned, ${memberServerIds.size} member)")
            trySend(sortedServers)
        }

        // Listen to owned servers
        ownedServersListener = serversCollection
            .whereEqualTo("owner_id", userId)
            .orderBy("created_at")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ServerFirestore", "Error listening to owned servers: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    // Clear and rebuild owned servers
                    ownedServerIds.clear()

                    val ownedServers = snapshot.documents.mapNotNull { doc ->
                        val server = doc.toObject<ServerDto>()
                        server?.serverId = doc.id
                        server
                    }

                    // Add/update owned servers in the combined map
                    ownedServers.forEach { server ->
                        allServers[server.serverId] = server
                        ownedServerIds.add(server.serverId)
                    }

                    android.util.Log.d("ServerFirestore", "Found ${ownedServers.size} owned servers")
                    sendCombinedServers()
                }
            }

        // Listen to member servers
        memberServersListener = firestore.collectionGroup("members")
            .whereEqualTo("user_id", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.e("ServerFirestore", "Error listening to member servers: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    // Clear and rebuild member server IDs
                    memberServerIds.clear()

                    val currentMemberServerIds = snapshot.documents.mapNotNull { memberDoc ->
                        memberDoc.reference.parent.parent?.id
                    }.distinct()

                    android.util.Log.d("ServerFirestore", "Found user as member in ${currentMemberServerIds.size} servers: $currentMemberServerIds")

                    if (currentMemberServerIds.isNotEmpty()) {
                        // Fetch member servers in chunks
                        var processedChunks = 0
                        val totalChunks = currentMemberServerIds.chunked(10).size

                        currentMemberServerIds.chunked(10).forEachIndexed { chunkIndex, serverIdChunk ->
                            android.util.Log.d("ServerFirestore", "Processing chunk ${chunkIndex + 1}/$totalChunks with IDs: $serverIdChunk")

                            // Process each server document individually
                            serverIdChunk.forEachIndexed { index, serverId ->
                                serversCollection.document(serverId).get()
                                    .addOnSuccessListener { serverDoc ->
                                        android.util.Log.d("ServerFirestore", "Fetching server by ID: $serverId, exists: ${serverDoc.exists()}")

                                        if (serverDoc.exists()) {
                                            val server = serverDoc.toObject<ServerDto>()
                                            server?.serverId = serverDoc.id
                                            android.util.Log.d("ServerFirestore", "Found member server: ${server?.serverId} - ${server?.name}")

                                            if (server != null) {
                                                // Add member servers to the combined map
                                                allServers[server.serverId] = server
                                                memberServerIds.add(server.serverId)
                                            }
                                        } else {
                                            android.util.Log.w("ServerFirestore", "Server document does not exist for ID: $serverId")
                                        }

                                        processedChunks++
                                        android.util.Log.d("ServerFirestore", "Processed document $processedChunks/${currentMemberServerIds.size}, total servers now: ${allServers.size}")

                                        // Send combined results after all documents are processed
                                        if (processedChunks >= currentMemberServerIds.size) {
                                            sendCombinedServers()
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        android.util.Log.e("ServerFirestore", "Error fetching server $serverId: ${e.message}")
                                        processedChunks++

                                        // Still send results even if some documents fail
                                        if (processedChunks >= currentMemberServerIds.size) {
                                            sendCombinedServers()
                                        }
                                    }
                            }
                        }
                    } else {
                        // No member servers found, just send what we have
                        android.util.Log.d("ServerFirestore", "No member servers found, sending owned servers only")
                        sendCombinedServers()
                    }
                }
            }

        awaitClose {
            android.util.Log.d("ServerFirestore", "Closing getUserServers listeners")
            ownedServersListener?.remove()
            memberServersListener?.remove()
        }
    }

    /**
     * Gets servers where the user is a member (but not necessarily the owner).
     * This is more complex as it requires querying the members subcollection.
     */
    private fun getServersWhereUserIsMember(userId: String): Flow<List<ServerDto>> = callbackFlow {
        // This is a complex query that requires querying all servers and checking their members
        // For better performance, you might want to maintain a separate "user_servers" collection
        // that maps users to their server memberships

        val listenerRegistration = firestore.collectionGroup("members")
            .whereEqualTo("user_id", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val serverIds = snapshot.documents.mapNotNull { memberDoc ->
                        // Get server ID from the document path
                        val serverPath = memberDoc.reference.parent.parent
                        serverPath?.id
                    }.distinct()

                    // Now fetch the actual server documents
                    if (serverIds.isNotEmpty()) {
                        // Note: Firestore has a limit on 'in' queries (10 items)
                        // For production, you might need to batch these queries
                        val servers = mutableListOf<ServerDto>()

                        serverIds.chunked(10).forEach { serverIdChunk ->
                            try {
                                val serverSnapshot = serversCollection
                                    .whereIn("serverId", serverIdChunk)
                                    .get()
                                    .result

                                serverSnapshot.documents.forEach { doc ->
                                    val server = doc.toObject<ServerDto>()
                                    if (server != null) {
                                        server.serverId = doc.id
                                        servers.add(server)
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("ServerFirestore", "Error fetching member servers: ${e.message}")
                            }
                        }

                        trySend(servers)
                    } else {
                        trySend(emptyList())
                    }
                }
            }

        awaitClose { listenerRegistration.remove() }
    }

    /**
     * Gets a specific server by ID.
     *
     * @param serverId The ID of the server to retrieve.
     * @return The ServerDto object if found, null otherwise.
     */
    suspend fun getServerById(serverId: String): ServerDto? {
        return try {
            android.util.Log.d("ServerFirestore", "Fetching server by ID: $serverId")

            val serverDoc = serversCollection.document(serverId).get().await()

            if (serverDoc.exists()) {
                val serverDto = serverDoc.toObject<ServerDto>()
                serverDto?.let {
                    // Ensure the serverId is set from the document ID
                    it.serverId = serverDoc.id
                    android.util.Log.d("ServerFirestore", "Successfully fetched server: ${it.name}")
                    it
                }
            } else {
                android.util.Log.w("ServerFirestore", "Server with ID $serverId not found in Firestore")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("ServerFirestore", "Failed to fetch server $serverId: ${e.message}", e)
            null
        }
    }
}
