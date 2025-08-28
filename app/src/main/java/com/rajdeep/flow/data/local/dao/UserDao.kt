package com.rajdeep.flow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rajdeep.flow.data.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the 'users' table.
 *
 * The @Dao annotation marks this interface as a Room DAO. DAOs are responsible for
 * defining the methods that access the database. Room generates the implementation at compile time.
 */
@Dao
interface UserDao {

    /**
     * Inserts or updates a user in the database.
     *
     * @param user The user object to be inserted or updated.
     * @OnConflict(Strategy.REPLACE) specifies that if a user with the same primary key
     * already exists, it should be replaced with the new data. This is perfect for
     * keeping local data in sync with a remote source like Firebase.
     * `suspend` indicates that this is a long-running operation and should be called
     * from a coroutine or another suspend function.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    /**
     * Inserts or updates a list of users in the database.
     * This is useful for bulk operations when syncing multiple users from Firebase.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllUsers(users: List<UserEntity>)

    /**
     * Retrieves a user by their ID.
     * @param userId The unique identifier of the user.
     * @return A Flow that emits the UserEntity or null if not found.
     */
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    /**
     * Retrieves all users from the database.
     * @return A Flow that emits a list of all UserEntity objects.
     */
    @Query("SELECT * FROM users ORDER BY username ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    /**
     * Deletes all users from the table.
     * Useful for clearing the entire local cache on user logout.
     */
    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()

    /**
     * Deletes a single user by their ID.
     */
    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun deleteUserById(userId: String)
}
