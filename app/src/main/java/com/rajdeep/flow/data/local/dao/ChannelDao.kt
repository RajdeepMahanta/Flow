package com.rajdeep.flow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajdeep.flow.data.local.entities.ChannelEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the 'channels' table.
 */
@Dao
interface ChannelDao {

    /**
     * Inserts or updates a list of channels.
     * This is the primary method for syncing channel data for a server.
     * @param channels The list of channels to be inserted or updated.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllChannels(channels: List<ChannelEntity>)

    /**
     * Retrieves all channels for a specific server, ordered by name.
     * @param serverId The ID of the server for which to retrieve channels.
     * @return A Flow that emits a list of ChannelEntity objects. The UI can observe
     * this Flow to reactively update the channel list when it changes.
     */
    @Query("SELECT * FROM channels WHERE serverId = :serverId ORDER BY name ASC")
    fun getChannelsForServer(serverId: String): Flow<List<ChannelEntity>>

    /**
     * Deletes all channels from the table.
     * Useful for clearing the entire local cache on user logout.
     */
    @Query("DELETE FROM channels")
    suspend fun deleteAllChannels()

    /**
     * Deletes all channels for a specific server.
     * This is useful for clearing stale channel data before refreshing from Firebase.
     */
    @Query("DELETE FROM channels WHERE serverId = :serverId")
    suspend fun deleteChannelsForServer(serverId: String)

    /**
     * Deletes a single channel by its ID.
     * This is useful when a single channel is deleted from Firebase.
     */
    @Query("DELETE FROM channels WHERE channelId = :channelId")
    suspend fun deleteChannelById(channelId: String)
}
