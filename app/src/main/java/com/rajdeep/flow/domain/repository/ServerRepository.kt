package com.rajdeep.flow.domain.repository

import com.rajdeep.flow.domain.model.Server
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the server repository.
 *
 * This defines the contract for all server-related data operations that the domain layer
 * needs, interacting with Firestore as the backend.
 */
interface ServerRepository {

    /**
     * Retrieves a flow of servers relevant to the given user.
     * Initially, this will fetch servers owned by the user.
     * The data is sourced from Firestore and provides real-time updates.
     *
     * @param userId The ID of the current user.
     * @return A Flow that emits a list of Server domain models.
     */
    fun getUserServers(userId: String): Flow<List<Server>>

    /**
     * Creates a new server in Firestore.
     *
     * @param server The Server domain model to create.
     * @return A Result containing the ID of the newly created server on success, or an error.
     */
    suspend fun createServer(server: Server): Result<String>

    /**
     * Renames an existing server.
     *
     * @param serverId The ID of the server to rename.
     * @param newServerName The new name for the server.
     * @return The updated Server domain model, or null if the renaming failed.
     */
    suspend fun renameServer(serverId: String, newServerName: String): Server?

    /**
     * Changes the icon of an existing server.
     *
     * @param serverId The ID of the server to update.
     * @param newIconUrl The new icon URL for the server (null to remove icon).
     * @return The updated Server domain model, or null if the update failed.
     */
    suspend fun changeServerIcon(serverId: String, newIconUrl: String?): Server?

    /**
     * Deletes an existing server.
     *
     * @param serverId The ID of the server to delete.
     * @return True if the server was deleted successfully, false otherwise.
     */
    suspend fun deleteServer(serverId: String): Boolean

    /**
     * Gets a specific server by its ID.
     *
     * @param serverId The ID of the server to retrieve.
     * @return The Server domain model if found, null otherwise.
     */
    suspend fun getServerById(serverId: String): Server?

    // Member management methods
    /**
     * Adds a member to a server with a specified role.
     *
     * @param serverId The ID of the server to add the member to.
     * @param userId The ID of the user to be added as a member.
     * @param role The role to assign to the new member (default is "member").
     * @return A Result indicating the success or failure of the operation.
     */
    suspend fun addMemberToServer(serverId: String, userId: String, role: String = "member"): Result<Unit>

    /**
     * Removes a member from a server.
     *
     * @param serverId The ID of the server to remove the member from.
     * @param userId The ID of the user to be removed from the server.
     * @return True if the member was removed successfully, false otherwise.
     */
    suspend fun leaveServer(serverId: String, userId: String): Boolean

    /**
     * Kicks a member from a server. This can only be done by the server owner.
     *
     * @param serverId The ID of the server to kick the member from.
     * @param memberUserId The ID of the member to be kicked.
     * @param ownerUserId The ID of the user attempting to kick (must be the server owner).
     * @return True if the member was kicked successfully, false otherwise.
     */
    suspend fun kickMember(serverId: String, memberUserId: String, ownerUserId: String): Boolean

    /**
     * Retrieves a flow of members for a specific server.
     * The member data includes user IDs and their roles within the server.
     *
     * @param serverId The ID of the server whose members are to be retrieved.
     * @return A Flow that emits a list of members (as maps of String to Any) for the server.
     */
    fun getServerMembers(serverId: String): Flow<List<Map<String, Any>>>

    // TODO: Add methods for:
    // - Updating server details
    // - Joining a server / managing memberships

    /**
     * Finds a server by its exact name.
     *
     * @param serverName The exact name of the server to find.
     * @return A Result containing the Server if found, or an error if not found.
     */
    suspend fun findServerByName(serverName: String): Result<Server?>

    /**
     * Checks if a user is already a member of a server.
     *
     * @param serverId The ID of the server to check.
     * @param userId The ID of the user to check.
     * @return True if the user is already a member, false otherwise.
     */
    suspend fun isUserMemberOfServer(serverId: String, userId: String): Boolean
}
