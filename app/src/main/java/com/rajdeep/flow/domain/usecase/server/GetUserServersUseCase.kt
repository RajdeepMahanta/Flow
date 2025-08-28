package com.rajdeep.flow.domain.usecase.server

import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.repository.ServerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * A use case for getting the list of servers a user belongs to.
 *
 * This class provides a clean way for the presentation layer to access the user's
 * server list from Firestore.
 */
class GetUserServersUseCase @Inject constructor(
    private val serverRepository: ServerRepository
) {

    /**
     * Executes the primary logic to get a flow of the user's servers from Firestore.
     * The UI will collect this Flow to display the server list.
     *
     * @param userId The ID of the current user.
     * @return A Flow that emits a list of Server domain models.
     */
    operator fun invoke(userId: String): Flow<List<Server>> {
        return serverRepository.getUserServers(userId)
    }
}
