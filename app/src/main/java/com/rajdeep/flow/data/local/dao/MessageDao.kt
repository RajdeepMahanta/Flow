package com.rajdeep.flow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajdeep.flow.data.local.entities.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the 'messages' table.
 */
@Dao
interface MessageDao {

    /**
     * Inserts or updates a single message.
     * @param message The message to be inserted or updated.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    /**
     * Inserts or updates a list of messages.
     * This is useful for fetching message history and caching it locally.
     * @param messages The list of messages to be inserted or updated.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllMessages(messages: List<MessageEntity>)

    /**
     * Retrieves all messages for a specific channel, ordered by timestamp.
     * This query will form the basis of the chat screen's message display.
     * @param channelId The ID of the channel for which to retrieve messages.
     * @return A Flow that emits a list of MessageEntity objects, ordered from oldest to newest.
     */
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun getMessagesForChannel(channelId: String): Flow<List<MessageEntity>>

    /**
     * Deletes a single message by its ID.
     * @param messageId The ID of the message to delete.
     */
    @Query("DELETE FROM messages WHERE messageId = :messageId")
    suspend fun deleteMessage(messageId: String)

    /**
     * Deletes all messages from the table.
     * Useful for clearing the entire local cache on user logout.
     */
    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    /**
     * Deletes all messages for a specific channel.
     * This is useful for clearing messages before syncing fresh data from Firebase.
     */
    @Query("DELETE FROM messages WHERE channelId = :channelId")
    suspend fun deleteMessagesForChannel(channelId: String)
}
