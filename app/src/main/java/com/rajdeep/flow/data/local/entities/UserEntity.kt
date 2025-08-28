package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a user in the local database.
 *
 * @Entity annotation marks this data class as a database table.
 * - `tableName`: Specifies the name of the table in the database. It's a good practice
 * to explicitly name tables.
 *
 * @PrimaryKey annotation identifies the primary key of the table.
 * - `userId`: This will be the unique identifier for each user record. It corresponds
 * to the user's ID from Firebase Authentication.
 *
 * Other properties of the class represent the columns in the table.
 * - `username`: The user's display name.
 * - `avatarUrl`: A URL pointing to the user's profile picture.
 * - `status`: The user's presence status (e.g., "Online", "Idle", "Offline").
 * - `email`: The user's email address.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,

    val username: String,
    val avatarUrl: String?,
    val status: String,
    val email: String
)
