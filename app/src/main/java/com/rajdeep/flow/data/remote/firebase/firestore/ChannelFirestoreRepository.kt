package com.rajdeep.flow.data.remote.firebase.firestore

import com.rajdeep.flow.data.remote.dto.ChannelDto
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for handling channel data in Firestore.
 * Channels are stored as a sub-collection within each server document.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class ChannelFirestoreRepository @Inject constructor(
    private val firestoreManager: FirestoreManager
) {

    /**
     * Creates a new channel document in a server's "channels" sub-collection.
     *
     * @param serverId The ID of the server where the channel will be created.
     * @param channelName The name for the new channel.
     * @param channelType The type of channel ("TEXT" or "VOICE").
     * @return The newly created ChannelDto if successful, otherwise null.
     */
    suspend fun createChannel(serverId: String, channelName: String, channelType: String): ChannelDto? {
        return try {
            android.util.Log.d("ChannelFirestore", "Creating channel '$channelName' ($channelType) in server: $serverId")

            val channelCollection = firestoreManager.getCollectionReference(FirestoreCollections.SERVERS)
                .document(serverId)
                .collection(FirestoreCollections.CHANNELS)

            val newChannelDoc = channelCollection.document()

            val channelDto = ChannelDto(
                channelId = newChannelDoc.id,
                name = channelName,
                type = channelType
            )

            android.util.Log.d("ChannelFirestore", "Attempting to write channel to Firebase: ${channelDto.channelId}")

            // Write to Firebase and wait for completion
            newChannelDoc.set(channelDto).await()

            android.util.Log.d("ChannelFirestore", "Successfully created channel '$channelName' with ID: ${channelDto.channelId}")
            channelDto
        } catch (e: Exception) {
            android.util.Log.e("ChannelFirestore", "Failed to create channel '$channelName' in server $serverId: ${e.message}", e)
            null
        }
    }

    /**
     * Fetches all channels for a specific server.
     *
     * @param serverId The ID of the server whose channels are to be fetched.
     * @return A list of ChannelDto objects. Returns an empty list on failure.
     */
    suspend fun getChannelsForServer(serverId: String): List<ChannelDto> {
        return try {
            android.util.Log.d("ChannelFirestore", "Fetching channels for server: $serverId")

            val querySnapshot = firestoreManager.getCollectionReference(FirestoreCollections.SERVERS)
                .document(serverId)
                .collection(FirestoreCollections.CHANNELS)
                .get()
                .await()

            android.util.Log.d("ChannelFirestore", "Found ${querySnapshot.documents.size} channel documents")

            val channels = querySnapshot.documents.mapNotNull { doc ->
                android.util.Log.d("ChannelFirestore", "Processing channel document: ${doc.id}, data: ${doc.data}")

                try {
                    val channelDto = doc.toObject(ChannelDto::class.java)
                    if (channelDto != null) {
                        // Manually set the channelId from the document ID
                        val channelWithId = channelDto.copy(channelId = doc.id)
                        android.util.Log.d("ChannelFirestore", "Successfully mapped channel: ${channelWithId.name} (${channelWithId.type})")
                        channelWithId
                    } else {
                        android.util.Log.w("ChannelFirestore", "Failed to convert document ${doc.id} to ChannelDto")
                        null
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChannelFirestore", "Error mapping channel document ${doc.id}: ${e.message}")
                    null
                }
            }

            android.util.Log.d("ChannelFirestore", "Successfully mapped ${channels.size} channels: ${channels.map { "${it.name} (${it.type})" }}")
            channels
        } catch (e: Exception) {
            android.util.Log.e("ChannelFirestore", "Error fetching channels for server $serverId: ${e.message}")
            emptyList()
        }
    }

    /**
     * Deletes a channel document from a server's "channels" sub-collection.
     *
     * @param serverId The ID of the server where the channel exists.
     * @param channelId The ID of the channel to be deleted.
     * @return True if the channel was successfully deleted, false otherwise.
     */
    suspend fun deleteChannel(serverId: String, channelId: String): Boolean {
        return try {
            firestoreManager.getCollectionReference(FirestoreCollections.SERVERS)
                .document(serverId)
                .collection(FirestoreCollections.CHANNELS)
                .document(channelId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            // Log error
            false
        }
    }

    /**
     * Renames a channel document in a server's "channels" sub-collection.
     *
     * @param serverId The ID of the server where the channel exists.
     * @param channelId The ID of the channel to be renamed.
     * @param newChannelName The new name for the channel.
     * @return The updated ChannelDto if successful, otherwise null.
     */
    suspend fun renameChannel(serverId: String, channelId: String, newChannelName: String): ChannelDto? {
        return try {
            val channelRef = firestoreManager.getCollectionReference(FirestoreCollections.SERVERS)
                .document(serverId)
                .collection(FirestoreCollections.CHANNELS)
                .document(channelId)

            // First, get the current channel data to preserve other fields
            val currentChannelSnapshot = channelRef.get().await()
            val currentChannel = currentChannelSnapshot.toObject(ChannelDto::class.java)

            if (currentChannel != null) {
                // Update only the name field
                val updatedChannel = currentChannel.copy(name = newChannelName)
                channelRef.set(updatedChannel).await()
                updatedChannel
            } else {
                null
            }
        } catch (e: Exception) {
            // Log error
            null
        }
    }
}
