package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.domain.model.Notification
import com.rajdeep.flow.domain.model.NotificationType
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.usecase.auth.GetCurrentUserUseCase
import com.rajdeep.flow.domain.usecase.notification.CreateTestNotificationsUseCase
import com.rajdeep.flow.domain.usecase.notification.GetNotificationsUseCase
import com.rajdeep.flow.domain.usecase.notification.MarkNotificationAsReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationAsReadUseCase: MarkNotificationAsReadUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val createTestNotificationsUseCase: CreateTestNotificationsUseCase,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<EditProfileEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            android.util.Log.d("NotificationViewModel", "🔄 Loading notifications...")
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    android.util.Log.d("NotificationViewModel", "👤 Current user: ${currentUser.uid}")
                    getNotificationsUseCase(currentUser.uid).collect { notifications ->
                        android.util.Log.d("NotificationViewModel", "📥 Received ${notifications.size} notifications in ViewModel")
                        notifications.forEachIndexed { index, notification ->
                            android.util.Log.d("NotificationViewModel", "📋 [$index] ${notification.type}: ${notification.title} - ${notification.message}")
                        }

                        _uiState.value = _uiState.value.copy(
                            notifications = notifications,
                            isLoading = false,
                            error = null
                        )
                        android.util.Log.d("NotificationViewModel", "✅ UI state updated with ${notifications.size} notifications")
                    }
                } else {
                    android.util.Log.e("NotificationViewModel", "❌ No current user found")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "User not authenticated"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load notifications: ${e.localizedMessage}"
                )
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    markNotificationAsReadUseCase(notificationId, currentUser.uid)
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationViewModel", "Error marking notification as read: ${e.message}")
            }
        }
    }

    fun markAsUnread(notificationId: String) {
        viewModelScope.launch {
            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    // We'll need to implement this in the repository
                    notificationRepository.markNotificationAsUnread(notificationId, currentUser.uid)
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationViewModel", "Error marking notification as unread: ${e.message}")
            }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            try {
                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser != null) {
                    val success = notificationRepository.deleteNotification(notificationId, currentUser.uid)
                    if (!success) {
                        android.util.Log.e("NotificationViewModel", "Failed to delete notification: $notificationId")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationViewModel", "Error deleting notification: ${e.message}")
            }
        }
    }

    fun testFCMToken() {
        viewModelScope.launch {
            try {
                android.util.Log.d("NotificationViewModel", "🧪 Testing FCM token generation...")
                val token = com.rajdeep.flow.utils.FCMTestHelper.testFCMToken()
                if (token != null) {
                    android.util.Log.d("NotificationViewModel", "✅ FCM Token obtained: ${token.take(20)}...")
                    _uiState.value = _uiState.value.copy(error = "FCM Token generated successfully! Check logs for details.")
                } else {
                    android.util.Log.e("NotificationViewModel", "❌ Failed to get FCM token")
                    _uiState.value = _uiState.value.copy(error = "Failed to generate FCM token. Check Firebase setup.")
                }
            } catch (e: Exception) {
                android.util.Log.e("NotificationViewModel", "❌ Error testing FCM token: ${e.message}")
                _uiState.value = _uiState.value.copy(error = "FCM token test failed: ${e.message}")
            }
        }
    }

    fun refreshNotifications() {
        loadNotifications()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun createTestNotifications() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val currentUser = getCurrentUserUseCase().firstOrNull()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "User not authenticated"
                    )
                    android.util.Log.e("NotificationViewModel", "No current user found")
                    return@launch
                }

                val userId = currentUser.uid
                val testUsername = currentUser.displayName ?: "TestUser"

                android.util.Log.d("NotificationViewModel", "Creating test notifications for user: $userId with username: $testUsername")

                // Test direct notification creation using the use case first
                android.util.Log.d("NotificationViewModel", "Attempting to create test notifications via use case...")
                val success = createTestNotificationsUseCase()

                if (success) {
                    android.util.Log.d("NotificationViewModel", "Use case reported success")
                } else {
                    android.util.Log.e("NotificationViewModel", "Use case reported failure")
                }

                android.util.Log.d("NotificationViewModel", "All test notifications processing complete")

                // Give Firebase time to process, then refresh
                kotlinx.coroutines.delay(3000)
                android.util.Log.d("NotificationViewModel", "Refreshing notifications after delay...")
                loadNotifications()

            } catch (e: Exception) {
                android.util.Log.e("NotificationViewModel", "Error creating test notifications: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error creating test notifications: ${e.localizedMessage}"
                )
            }
        }
    }
}

data class NotificationUiState(
    val notifications: List<Notification> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
