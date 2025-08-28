package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.usecase.user.GetUserUseCase
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemberViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val serverRepository: ServerRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _members = MutableStateFlow<List<User>>(emptyList())
    val members: StateFlow<List<User>> = _members.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentServerId: String? = null

    /**
     * Loads all members of a server by fetching member data from Firestore
     * and then getting user details for each member.
     */
    fun loadServerMembers(serverId: String) {
        currentServerId = serverId
        viewModelScope.launch {
            _isLoading.value = true
            android.util.Log.d("MemberViewModel", "Loading members for server: $serverId")

            try {
                serverRepository.getServerMembers(serverId).collect { memberDataList ->
                    android.util.Log.d("MemberViewModel", "Found ${memberDataList.size} member documents")

                    if (memberDataList.isEmpty()) {
                        android.util.Log.w("MemberViewModel", "No member documents found for server: $serverId")
                        _members.value = emptyList()
                        _isLoading.value = false
                        return@collect
                    }

                    // Extract user IDs from member documents
                    val userIds = memberDataList.mapNotNull { memberData ->
                        val userId = memberData["user_id"] as? String
                        val role = memberData["role"] as? String ?: "member"
                        android.util.Log.d("MemberViewModel", "Processing member: userId=$userId, role=$role")
                        userId
                    }

                    android.util.Log.d("MemberViewModel", "Extracted ${userIds.size} user IDs: $userIds")

                    // Fetch all users sequentially and always try to get fresh data
                    val memberUsers = mutableListOf<User>()

                    for (userId in userIds) {
                        try {
                            android.util.Log.d("MemberViewModel", "Fetching user details for: $userId")

                            // Always try to fetch fresh data from remote to get latest status
                            val remoteUser = userRepository.fetchAndCacheRemoteUser(userId)
                            if (remoteUser != null) {
                                android.util.Log.d("MemberViewModel", "Fetched fresh user data: ${remoteUser.username} (status: ${remoteUser.status})")
                                memberUsers.add(remoteUser)
                            } else {
                                android.util.Log.w("MemberViewModel", "Failed to fetch user from remote for ID: $userId, trying cache")

                                // Fallback to cached data if remote fetch fails
                                val cachedUser = getUserUseCase(userId).firstOrNull()
                                if (cachedUser != null) {
                                    android.util.Log.d("MemberViewModel", "Using cached user data: ${cachedUser.username} (status: ${cachedUser.status})")
                                    memberUsers.add(cachedUser)
                                } else {
                                    android.util.Log.e("MemberViewModel", "No data found for user ID: $userId")
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("MemberViewModel", "Error fetching user $userId: ${e.message}", e)
                        }
                    }

                    android.util.Log.d("MemberViewModel", "Final member list size: ${memberUsers.size}")
                    _members.value = memberUsers
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                android.util.Log.e("MemberViewModel", "Error loading server members: ${e.message}", e)
                _members.value = emptyList()
                _isLoading.value = false
            }
        }

        // Start periodic refresh to keep status information up to date
        startPeriodicRefresh()
    }

    /**
     * Starts a periodic refresh of member status data to ensure real-time updates
     */
    private fun startPeriodicRefresh() {
        viewModelScope.launch {
            while (currentServerId != null) {
                delay(30000) // Refresh every 30 seconds
                currentServerId?.let { serverId ->
                    refreshMemberStatuses(serverId)
                }
            }
        }
    }

    /**
     * Refreshes only the status information for current members without full reload
     */
    private fun refreshMemberStatuses(serverId: String) {
        viewModelScope.launch {
            try {
                val currentMembers = _members.value
                if (currentMembers.isNotEmpty()) {
                    android.util.Log.d("MemberViewModel", "Refreshing status for ${currentMembers.size} members")

                    val updatedMembers = currentMembers.map { member ->
                        try {
                            // Fetch fresh user data to get latest status
                            val freshUser = userRepository.fetchAndCacheRemoteUser(member.userId)
                            if (freshUser != null) {
                                android.util.Log.d("MemberViewModel", "Updated status for ${member.username}: ${member.status} -> ${freshUser.status}")
                                freshUser
                            } else {
                                member // Keep existing data if fetch fails
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("MemberViewModel", "Error refreshing status for ${member.username}: ${e.message}")
                            member // Keep existing data if error occurs
                        }
                    }

                    _members.value = updatedMembers
                }
            } catch (e: Exception) {
                android.util.Log.e("MemberViewModel", "Error during periodic status refresh: ${e.message}")
            }
        }
    }
}
