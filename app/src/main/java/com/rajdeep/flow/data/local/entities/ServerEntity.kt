package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a server (or guild) in the local database.
 *
 * @Entity annotation marks this data class as a database table.
 * - `tableName`: Specifies the name of the table as "servers".
 *
 * @PrimaryKey annotation identifies the primary key of the table.
 * - `serverId`: The unique identifier for each server, corresponding to its ID in Firestore.
 *
 * Properties:
 * - `name`: The display name of the server.
 * - `iconUrl`: A URL for the server's icon image.
 * - `ownerId`: The `userId` of the user who owns the server. This can be used to establish
 * a relationship with the `users` table.
 * - `memberCount`: The number of members currently in the server.
 */
@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey
    val serverId: String,

    val name: String,
    val iconUrl: String?,
    val ownerId: String,
    val memberCount: Int
)
