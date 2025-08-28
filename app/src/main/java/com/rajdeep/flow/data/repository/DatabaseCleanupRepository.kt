package com.rajdeep.flow.data.repository

import com.rajdeep.flow.data.local.dao.MessageDao
import com.rajdeep.flow.data.local.dao.ChannelDao
import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.dao.UserDao
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing database cleanup when switching user accounts.
 * This helps prevent foreign key constraint errors and data conflicts.
 */
@Singleton
class DatabaseCleanupRepository @Inject constructor(
    private val messageDao: MessageDao,
    private val channelDao: ChannelDao,
    private val serverDao: ServerDao,
    private val userDao: UserDao
) {

    /**
     * Clears all local data when switching user accounts.
     * This prevents foreign key constraint violations and data conflicts.
     */
    suspend fun clearAllLocalData() {
        try {
            android.util.Log.d("DatabaseCleanup", "🧹 Clearing all local data...")

            // Clear in order to avoid foreign key constraint violations
            messageDao.deleteAllMessages()
            channelDao.deleteAllChannels()
            serverDao.deleteAllServers()
            userDao.deleteAllUsers()

            android.util.Log.d("DatabaseCleanup", "✅ All local data cleared successfully")
        } catch (e: Exception) {
            android.util.Log.e("DatabaseCleanup", "❌ Failed to clear local data: ${e.message}", e)
            throw e
        }
    }
}
