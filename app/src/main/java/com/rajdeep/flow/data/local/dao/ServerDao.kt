package com.rajdeep.flow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajdeep.flow.data.local.entities.ServerEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the 'servers' table.
 */
@Dao
interface ServerDao {

    /**
     * Inserts or updates a single server in the database.
     * @param server The server to be inserted or updated.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServer(server: ServerEntity)

    /**
     * Inserts or updates a list of servers.
     * This is highly efficient for syncing a list of servers from a remote source.
     * @param servers The list of servers to be inserted or updated.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllServers(servers: List<ServerEntity>)

    /**
     * Retrieves a single server by its ID.
     * @param serverId The ID of the server to retrieve.
     * @return A Flow emitting the ServerEntity, which can be null if not found.
     */
    @Query("SELECT * FROM servers WHERE serverId = :serverId")
    fun getServerById(serverId: String): Flow<ServerEntity?>

    /**
     * Retrieves all servers from the database, ordered by name.
     * @return A Flow that emits a list of all ServerEntity objects. The UI can
     * observe this Flow to reactively update the server list whenever it changes.
     */
    @Query("SELECT * FROM servers ORDER BY name ASC")
    fun getAllServers(): Flow<List<ServerEntity>>

    /**
     * Deletes all servers from the table.
     * Useful for clearing the entire local cache on user logout.
     */
    @Query("DELETE FROM servers")
    suspend fun deleteAllServers()

    /**
     * Deletes a single server by its ID.
     */
    @Query("DELETE FROM servers WHERE serverId = :serverId")
    suspend fun deleteServerById(serverId: String)
}
