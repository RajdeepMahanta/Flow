package com.rajdeep.flow.domain.model

/**
 * Represents a Server (or Guild) in the domain layer.
 *
 * This is a clean data class that represents the core business object of a "Server".
 * It is decoupled from any data source implementation details. The UI and Use Case
 * layers will work directly with this model.
 *
 * @param serverId The unique identifier for the server.
 * @param name The display name of the server.
 * @param iconUrl An optional URL for the server's icon.
 * @param ownerId The user ID of the person who owns the server.
 * @param memberCount The total number of members in the server.
 * @param createdAt Timestamp of when the server was created.
 */
data class Server(
    val serverId: String,
    val name: String,
    val iconUrl: String?,
    val ownerId: String,
    val memberCount: Int,
    val createdAt: Long? = null // Added this line
)
