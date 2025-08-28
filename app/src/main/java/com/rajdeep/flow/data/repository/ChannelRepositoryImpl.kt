package com.rajdeep.flow.data.repository

import com.rajdeep.flow.data.local.dao.ChannelDao
import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.entities.ChannelEntity
import com.rajdeep.flow.data.local.entities.ServerEntity
import com.rajdeep.flow.data.remote.dto.ChannelDto
import com.rajdeep.flow.data.remote.dto.ServerDto
import com.rajdeep.flow.data.remote.firebase.firestore.ChannelFirestoreRepository
import com.rajdeep.flow.data.remote.firebase.firestore.ServerFirestoreRepository
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.repository.ChannelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of the ChannelRepository interface.
 * This class coordinates channel data between local (Room) and remote (Firestore) sources.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class ChannelRepositoryImpl @Inject constructor(
    private val channelDao: ChannelDao,
    private val serverDao: ServerDao,
    private val channelFirestoreRepository: ChannelFirestoreRepository,
    private val serverFirestoreRepository: ServerFirestoreRepository
) : ChannelRepository {

    /**
     * Retrieves a flow of channels for a given server from the local database.
     * @param serverId The ID of the server to get channels for.
     */
    override fun getChannelsForServer(serverId: String): Flow<List<Channel>> {
        return channelDao.getChannelsForServer(serverId).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Refreshes the local channel cache for a specific server from Firestore.
     * Fixed to prevent race conditions on older Android versions.
     * @param serverId The ID of the server whose channels need to be refreshed.
     */
    override suspend fun refreshChannelsForServer(serverId: String) {
        android.util.Log.d("ChannelRepository", "Refreshing channels for server: $serverId")

        try {
            // CRITICAL FIX: Ensure the server exists in local database before inserting channels
            // This prevents FOREIGN KEY constraint failures
            ensureServerExistsLocally(serverId)

            // First fetch fresh data from Firebase
            android.util.Log.d("ChannelRepository", "Fetching channels from Firebase for server: $serverId")
            val remoteChannels = channelFirestoreRepository.getChannelsForServer(serverId)
            android.util.Log.d("ChannelRepository", "Found ${remoteChannels.size} channels in Firebase: ${remoteChannels.map { "${it.name} (${it.type})" }}")

            // Always update the local database with the fetched data (even if empty)
            // This ensures we have the most current state from Firebase
            android.util.Log.d("ChannelRepository", "Updating local database with fetched channels")

            // Clear existing channels for this server first to ensure clean state
            channelDao.deleteChannelsForServer(serverId)
            android.util.Log.d("ChannelRepository", "Cleared existing channels for server: $serverId")

            // Insert the fresh data (even if empty list)
            if (remoteChannels.isNotEmpty()) {
                val channelEntities = remoteChannels.map { it.toEntity(serverId) }
                channelDao.upsertAllChannels(channelEntities)
                android.util.Log.d("ChannelRepository", "Inserted ${channelEntities.size} fresh channels into local database")
            } else {
                android.util.Log.d("ChannelRepository", "No channels found in Firebase for server: $serverId - local cache cleared")
            }

            // Add a small delay to ensure Room database operations are fully committed
            // This is crucial for preventing race conditions on slower devices
            kotlinx.coroutines.delay(100)
            android.util.Log.d("ChannelRepository", "Channel refresh completed for server: $serverId")

        } catch (e: Exception) {
            android.util.Log.e("ChannelRepository", "Failed to refresh channels for server $serverId: ${e.message}", e)
            // On error, don't clear existing channels - keep what we have
            throw e // Re-throw to let the caller handle the error
        }
    }

    /**
     * Ensures that a server exists in the local database before trying to insert channels.
     * This prevents FOREIGN KEY constraint failures.
     */
    private suspend fun ensureServerExistsLocally(serverId: String) {
        android.util.Log.d("ChannelRepository", "Checking if server $serverId exists locally...")

        // Check if server exists in local database
        val existingServer = serverDao.getServerById(serverId).first()

        if (existingServer == null) {
            android.util.Log.d("ChannelRepository", "Server $serverId not found locally, fetching from Firebase...")

            try {
                // Fetch server from Firebase
                val serverDto = serverFirestoreRepository.getServerById(serverId)

                if (serverDto != null) {
                    // Convert to entity and insert
                    val serverEntity = serverDto.toEntity()
                    serverDao.upsertServer(serverEntity)
                    android.util.Log.d("ChannelRepository", "Successfully inserted server $serverId into local database")
                } else {
                    android.util.Log.w("ChannelRepository", "Server $serverId not found in Firebase - creating placeholder")
                    // Create a placeholder server entity to satisfy foreign key constraint
                    val placeholderServer = ServerEntity(
                        serverId = serverId,
                        name = "Unknown Server",
                        iconUrl = null,
                        ownerId = "",
                        memberCount = 0
                    )
                    serverDao.upsertServer(placeholderServer)
                    android.util.Log.d("ChannelRepository", "Created placeholder server $serverId in local database")
                }
            } catch (e: Exception) {
                android.util.Log.e("ChannelRepository", "Failed to fetch/insert server $serverId: ${e.message}", e)
                // Create a minimal placeholder to prevent foreign key constraint failure
                val placeholderServer = ServerEntity(
                    serverId = serverId,
                    name = "Unknown Server",
                    iconUrl = null,
                    ownerId = "",
                    memberCount = 0
                )
                serverDao.upsertServer(placeholderServer)
                android.util.Log.d("ChannelRepository", "Created fallback placeholder server $serverId")
            }
        } else {
            android.util.Log.d("ChannelRepository", "Server $serverId already exists locally")
        }
    }

    /**
     * Creates a new channel remotely and then refreshes the local cache.
     * @param serverId The ID of the server where the channel will be created.
     * @param channelName The name for the new channel.
     * @param channelType The type of channel ("TEXT" or "VOICE").
     * @return The newly created Channel domain model, or null on failure.
     */
    override suspend fun createChannel(serverId: String, channelName: String, channelType: String): Channel? {
        // Check if the server exists locally before creating a channel
        val serverExists = serverDao.getServerById(serverId) != null
        if (!serverExists) {
            android.util.Log.e("ChannelRepository", "Server with ID $serverId does not exist - cannot create channel")
            return null
        }

        val newChannelDto = channelFirestoreRepository.createChannel(serverId, channelName, channelType)
        return if (newChannelDto != null) {
            // After creating, refresh the entire list for this server
            refreshChannelsForServer(serverId)
            newChannelDto.toDomainModel(serverId) // Fixed: Pass serverId parameter
        } else {
            null
        }
    }

    override suspend fun deleteChannel(serverId: String, channelId: String): Boolean {
        val success = channelFirestoreRepository.deleteChannel(serverId, channelId)
        if (success) {
            channelDao.deleteChannelById(channelId)
        }
        return success
    }

    override suspend fun renameChannel(serverId: String, channelId: String, newChannelName: String): Channel? {
        val updatedChannelDto = channelFirestoreRepository.renameChannel(serverId, channelId, newChannelName)
        return if (updatedChannelDto != null) {
            // After renaming, refresh the entire list for this server to get the updated data
            refreshChannelsForServer(serverId)
            updatedChannelDto.toDomainModel(serverId) // Fixed: Pass serverId parameter
        } else {
            null
        }
    }
}

/**
 * Extension function to map a ChannelDto (remote model) to a ChannelEntity (local db model).
 * Note that we need to pass the serverId because the ChannelDto itself doesn't contain it.
 */
private fun ChannelDto.toEntity(serverId: String): ChannelEntity {
    return ChannelEntity(
        channelId = this.channelId,
        serverId = serverId,
        name = this.name,
        type = this.type,
        topic = this.topic
    )
}

/**
 * Extension function to map a ChannelEntity (local db model) to a Channel (domain model).
 */
private fun ChannelEntity.toDomainModel(): Channel {
    return Channel(
        channelId = this.channelId,
        serverId = this.serverId,
        name = this.name,
        type = this.type,
        topic = this.topic
    )
}

/**
 * Extension function to map a ChannelDto (remote model) to a Channel (domain model).
 * WARNING: This should only be used when the serverId is not available from context.
 * The serverId will be empty and needs to be set properly before using this Channel.
 */
private fun ChannelDto.toDomainModel(serverId: String = ""): Channel {
    return Channel(
        channelId = this.channelId,
        serverId = serverId, // Now properly set from parameter
        name = this.name,
        type = this.type,
        topic = this.topic
    )
}

/**
 * Extension function to map a ServerDto (remote model) to a ServerEntity (local db model).
 */
private fun ServerDto.toEntity(): ServerEntity {
    return ServerEntity(
        serverId = this.serverId,
        name = this.name,
        iconUrl = this.iconUrl,
        ownerId = this.ownerId,
        memberCount = this.memberCount
    )
}
