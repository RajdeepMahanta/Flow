package com.rajdeep.flow.data.repository

import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.entities.ServerEntity
import com.rajdeep.flow.data.remote.dto.ServerDto
import com.rajdeep.flow.data.remote.firebase.firestore.ServerFirestoreRepository
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of the ServerRepository interface.
 * This class directly interacts with ServerFirestoreRepository to manage server data in Firestore
 * and caches servers locally using ServerDao.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class ServerRepositoryImpl @Inject constructor(
    private val serverFirestoreRepository: ServerFirestoreRepository,
    private val serverDao: ServerDao
) : ServerRepository {

    override fun getUserServers(userId: String): Flow<List<Server>> {
        return serverFirestoreRepository.getUserServers(userId).map { dtoList ->
            dtoList.map { dto -> dto.toDomain() }
        }
    }

    override suspend fun createServer(server: Server): Result<String> {
        val serverDto = server.toDto()

        return serverFirestoreRepository.createServer(serverDto).also { result ->
            // If server creation in Firebase was successful, cache it locally
            result.onSuccess { serverId ->
                try {
                    val serverWithId = server.copy(serverId = serverId)
                    val serverEntity = serverWithId.toEntity()
                    serverDao.upsertServer(serverEntity)
                } catch (e: Exception) {
                    // Log the error but don't fail the entire operation
                    // since the server was created successfully in Firebase
                    e.printStackTrace()
                }
            }
        }
    }

    override suspend fun renameServer(serverId: String, newServerName: String): Server? {
        val updatedServerDto = serverFirestoreRepository.renameServer(serverId, newServerName)
        return if (updatedServerDto != null) {
            try {
                // Update the local cache with the new server name
                val updatedServer = updatedServerDto.toDomain()
                val serverEntity = updatedServer.toEntity()
                serverDao.upsertServer(serverEntity)
                updatedServer
            } catch (e: Exception) {
                // If local update fails, still return the updated server
                // since the remote update was successful
                e.printStackTrace()
                updatedServerDto.toDomain()
            }
        } else {
            null
        }
    }

    override suspend fun changeServerIcon(serverId: String, newIconUrl: String?): Server? {
        val updatedServerDto = serverFirestoreRepository.changeServerIcon(serverId, newIconUrl)
        return if (updatedServerDto != null) {
            try {
                // Update the local cache with the new server icon
                val updatedServer = updatedServerDto.toDomain()
                val serverEntity = updatedServer.toEntity()
                serverDao.upsertServer(serverEntity)
                updatedServer
            } catch (e: Exception) {
                // If local update fails, still return the updated server
                // since the remote update was successful
                e.printStackTrace()
                updatedServerDto.toDomain()
            }
        } else {
            null
        }
    }

    override suspend fun deleteServer(serverId: String): Boolean {
        val success = serverFirestoreRepository.deleteServer(serverId)
        if (success) {
            try {
                // Remove the server from local cache
                serverDao.deleteServerById(serverId)
            } catch (e: Exception) {
                // Log local deletion error but don't fail the entire operation
                // since the remote deletion was successful
                e.printStackTrace()
            }
        }
        return success
    }

    override suspend fun addMemberToServer(serverId: String, userId: String, role: String): Result<Unit> {
        return serverFirestoreRepository.addMemberToServer(serverId, userId, role)
    }

    override suspend fun leaveServer(serverId: String, userId: String): Boolean {
        return serverFirestoreRepository.leaveServer(serverId, userId)
    }

    override suspend fun kickMember(serverId: String, memberUserId: String, ownerUserId: String): Boolean {
        return serverFirestoreRepository.kickMember(serverId, memberUserId, ownerUserId)
    }

    override fun getServerMembers(serverId: String): Flow<List<Map<String, Any>>> {
        return serverFirestoreRepository.getServerMembers(serverId)
    }

    override suspend fun findServerByName(serverName: String): Result<Server?> {
        return try {
            val serverDto = serverFirestoreRepository.findServerByName(serverName)
            if (serverDto != null) {
                Result.success(serverDto.toDomain())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isUserMemberOfServer(serverId: String, userId: String): Boolean {
        return serverFirestoreRepository.isUserMemberOfServer(serverId, userId)
    }

    override suspend fun getServerById(serverId: String): Server? {
        return try {
            val serverDto = serverFirestoreRepository.getServerById(serverId)
            serverDto?.toDomain()
        } catch (e: Exception) {
            android.util.Log.e("ServerRepositoryImpl", "Error getting server by ID: ${e.message}")
            null
        }
    }
}

// --- Mappers ---

fun ServerDto.toDomain(): Server {
    return Server(
        serverId = this.serverId, // serverId should be populated by FirestoreRepository from document ID
        name = this.name,
        iconUrl = this.iconUrl,
        ownerId = this.ownerId,
        memberCount = this.memberCount, // Assuming memberCount is directly stored
        createdAt = this.createdAt?.time // Direct assignment
    )
}

fun Server.toDto(): ServerDto {
    return ServerDto(
        // serverId is often generated by Firestore or set based on a path,
        // so we might not need to set it here if we're adding a new document.
        // If updating an existing document, serverId must be the document's ID.
        // For creation with .add(), Firestore generates it. Let ServerFirestoreRepository handle ID logic.
        serverId = this.serverId.ifEmpty { "" }, // Let Firestore handle ID generation if empty
        name = this.name,
        iconUrl = this.iconUrl,
        ownerId = this.ownerId,
        memberCount = this.memberCount,
        createdAt = this.createdAt?.let{Date(it)}, // Direct assignment
        updatedAt = Date()  // Set to current Date
    )
}

fun Server.toEntity(): ServerEntity {
    return ServerEntity(
        serverId = this.serverId,
        name = this.name,
        iconUrl = this.iconUrl,
        ownerId = this.ownerId,
        memberCount = this.memberCount
    )
}
