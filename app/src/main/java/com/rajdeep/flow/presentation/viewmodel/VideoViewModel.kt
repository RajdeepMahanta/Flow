package com.rajdeep.flow.presentation.viewmodel

import android.app.Application
import android.content.Intent
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.common.util.concurrent.ListenableFuture
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.repository.UserRepository
import com.rajdeep.flow.domain.repository.VideoCallRepository
import com.rajdeep.flow.domain.usecase.video.JoinVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.LeaveVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.ToggleCameraUseCase
import com.rajdeep.flow.domain.usecase.video.ToggleMicUseCase
import com.rajdeep.flow.domain.usecase.video.ToggleScreenShareUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface VideoUiEvent {
    data class ShowSnackbar(val message: String) : VideoUiEvent
    object RequestMediaProjectionPermission : VideoUiEvent
    object RequestCameraPermission : VideoUiEvent
    data class StartScreenCaptureService(val resultCode: Int, val data: Intent) : VideoUiEvent
    object StopScreenCaptureService : VideoUiEvent
    object ShowCameraPermissionDeniedSnackbar : VideoUiEvent // Added event
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val application: Application, 
    private val userRepository: UserRepository,
    private val videoCallRepository: VideoCallRepository,
    private val joinVideoCallUseCase: JoinVideoCallUseCase,
    private val leaveVideoCallUseCase: LeaveVideoCallUseCase,
    private val toggleCameraUseCase: ToggleCameraUseCase,
    private val toggleScreenShareUseCase: ToggleScreenShareUseCase,
    private val toggleMicUseCase: ToggleMicUseCase
) : ViewModel() {

    private val _videoState = MutableStateFlow<VideoScreenState>(VideoScreenState.Idle)
    val videoState = _videoState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<VideoUiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    private val _cameraSurfaceProvider = MutableStateFlow<Preview.SurfaceProvider?>(null)
    val cameraSurfaceProvider: StateFlow<Preview.SurfaceProvider?> = _cameraSurfaceProvider.asStateFlow()

    private val TAG = "VideoViewModel"

    private var videoSessionObserverJob: Job? = null
    private var currentActiveVideoChannelId: String? = null
    val activeVideoChannelId: String?
        get() = currentActiveVideoChannelId

    private var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraPreviewUseCase: Preview? = null
    private var currentLensFacing: Int = CameraSelector.LENS_FACING_FRONT // Added for camera switching

    init {
        if (cameraProviderFuture == null) {
            cameraProviderFuture = ProcessCameraProvider.getInstance(application)
            cameraProviderFuture?.addListener({
                try {
                    cameraProvider = cameraProviderFuture?.get()
                    Log.d(TAG, "ProcessCameraProvider initialized.")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to get ProcessCameraProvider", e)
                }
            }, ContextCompat.getMainExecutor(application))
        }
    }

    fun onJoinVideoCall(channelId: String) {
        if (_videoState.value == VideoScreenState.Loading || (_videoState.value is VideoScreenState.Connected && currentActiveVideoChannelId == channelId)) {
            return
        }
        videoSessionObserverJob?.cancel()
        currentActiveVideoChannelId = channelId

        val currentUserId = userRepository.getCurrentUserId()
        if (currentUserId == null) {
            viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("User not authenticated. Cannot join call.")) }
            _videoState.value = VideoScreenState.Error("User not authenticated. Cannot join call.")
            return
        }

        viewModelScope.launch {
            _videoState.value = VideoScreenState.Loading
            val result = joinVideoCallUseCase(channelId, currentUserId)
            result.fold(
                onSuccess = { videoSessionResult ->
                    val localUser = videoSessionResult.participants.find { it.userId == currentUserId }
                    val currentUserProfile = userRepository.getUser(currentUserId).firstOrNull()
                    Log.d(TAG, "Local user avatarUrl: ${currentUserProfile?.avatarUrl}")
                    val updatedParticipants = videoSessionResult.participants.map { participant ->
                        if (participant.userId == currentUserId && currentUserProfile?.avatarUrl != null) {
                            Log.d(TAG, "Mapping local user with avatarUrl: ${currentUserProfile.avatarUrl}")
                            User(
                                userId = participant.userId,
                                username = participant.username,
                                avatarUrl = currentUserProfile.avatarUrl,
                                status = participant.status,
                                email = participant.email,
                                isCameraOn = participant.isCameraOn,
                                isSpeaking = participant.isSpeaking,
                                isSharingScreen = participant.isSharingScreen,
                                isMicOn = participant.isMicOn,
                                isDeafened = participant.isDeafened
                            )
                        } else {
                            User(
                                userId = participant.userId,
                                username = participant.username,
                                avatarUrl = participant.avatarUrl,
                                status = participant.status,
                                email = participant.email,
                                isCameraOn = participant.isCameraOn,
                                isSpeaking = participant.isSpeaking,
                                isSharingScreen = participant.isSharingScreen,
                                isMicOn = participant.isMicOn,
                                isDeafened = participant.isDeafened
                            )
                        }
                    }
                    _videoState.value = VideoScreenState.Connected(
                        participants = updatedParticipants,
                        isCameraOn = localUser?.isCameraOn ?: false,
                        isMicOn = localUser?.isMicOn ?: true,
                        isDeafened = false,
                        isScreenSharing = localUser?.isSharingScreen ?: false
                    )
                    observeVideoParticipantUpdates(channelId)
                },
                onFailure = { exception ->
                    _videoState.value = VideoScreenState.Error(exception.message ?: "Unknown error joining call")
                    currentActiveVideoChannelId = null
                }
            )
        }
    }

    private fun observeVideoParticipantUpdates(channelId: String) {
        videoSessionObserverJob = viewModelScope.launch {
            try {
                videoCallRepository.observeVideoSessionUpdates(channelId).collectLatest { videoSessionResult ->
                    _videoState.update {
                        if (it is VideoScreenState.Connected && currentActiveVideoChannelId == channelId) {
                            val localUserId = userRepository.getCurrentUserId()
                            val localUserInUpdate = videoSessionResult.participants.find { p -> p.userId == localUserId }
                            val remoteSharer = videoSessionResult.participants.find { p -> p.isSharingScreen && p.userId != localUserId }
                            
                            val newLocalScreenShareState = if (remoteSharer != null && it.isScreenSharing) false else (localUserInUpdate?.isSharingScreen ?: it.isScreenSharing)
                            val newLocalMicState = localUserInUpdate?.isMicOn ?: it.isMicOn
                            val newLocalCameraState = localUserInUpdate?.isCameraOn ?: it.isCameraOn

                            val currentUserProfile = userRepository.getUser(localUserId!!).firstOrNull()
                            val updatedParticipants = videoSessionResult.participants.map { participant ->
                                if (participant.userId == localUserId && currentUserProfile?.avatarUrl != null) {
                                    User(
                                        userId = participant.userId,
                                        username = participant.username,
                                        avatarUrl = currentUserProfile.avatarUrl,
                                        status = participant.status,
                                        email = participant.email,
                                        isCameraOn = participant.isCameraOn,
                                        isSpeaking = participant.isSpeaking,
                                        isSharingScreen = participant.isSharingScreen,
                                        isMicOn = participant.isMicOn,
                                        isDeafened = participant.isDeafened
                                    )
                                } else {
                                    User(
                                        userId = participant.userId,
                                        username = participant.username,
                                        avatarUrl = participant.avatarUrl,
                                        status = participant.status,
                                        email = participant.email,
                                        isCameraOn = participant.isCameraOn,
                                        isSpeaking = participant.isSpeaking,
                                        isSharingScreen = participant.isSharingScreen,
                                        isMicOn = participant.isMicOn,
                                        isDeafened = participant.isDeafened
                                    )
                                }
                            }
                            it.copy(
                                participants = updatedParticipants,
                                isScreenSharing = newLocalScreenShareState,
                                isMicOn = newLocalMicState,
                                isCameraOn = newLocalCameraState
                            )
                        } else {
                            it
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "observeVideoParticipantUpdates: Error collecting for $channelId", e)
            }
        }
    }

    fun onCameraToggle(enable: Boolean, lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        val currentState = _videoState.value
        if (currentState !is VideoScreenState.Connected) return

        viewModelScope.launch {
            val result = toggleCameraUseCase(enable)
            result.fold(
                onSuccess = {
                    _videoState.update {
                        if (it is VideoScreenState.Connected) it.copy(isCameraOn = enable) else it
                    }
                    if (enable) {
                        startCameraPreview(lifecycleOwner, previewView)
                    } else {
                        stopCameraPreview()
                    }
                },
                onFailure = { exception ->
                    _uiEvents.emit(VideoUiEvent.ShowSnackbar(exception.message ?: "Error toggling camera"))
                }
            )
        }
    }

    fun onCameraPermissionDenied() { // Added function
        viewModelScope.launch {
            _uiEvents.emit(VideoUiEvent.ShowCameraPermissionDeniedSnackbar)
        }
    }

    private fun startCameraPreview(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        val provider = cameraProvider ?: run {
            Log.e(TAG, "CameraProvider not available when trying to start preview.")
            cameraProviderFuture?.get()?.let { cameraProvider = it }
            if (cameraProvider == null) {
                viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("Camera provider not ready. Please try again."))}
                return
            }
            cameraProvider!! 
        }

        try {
            provider.unbindAll() // Ensure no previous bindings interfere
        } catch (e: Exception) {
            Log.e(TAG, "Error unbinding previous camera use cases before startCameraPreview", e)
        }

        cameraPreviewUseCase = Preview.Builder().build()
        currentLensFacing = CameraSelector.LENS_FACING_FRONT 
        val cameraSelector = CameraSelector.Builder().requireLensFacing(currentLensFacing).build()

        try {
            cameraPreviewUseCase?.setSurfaceProvider(previewView.surfaceProvider)
            Log.d(TAG, "Binding camera preview to lifecycle with selector: $cameraSelector")
            provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                cameraPreviewUseCase
            )
            Log.d(TAG, "Camera preview bound successfully.")
        } catch (exc: Exception) {
            Log.e(TAG, "Use case binding failed for camera preview", exc)
            _cameraSurfaceProvider.value = null 
            viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("Failed to bind camera: ${exc.message}"))}
        }
    }

    private fun stopCameraPreview() {
        cameraProvider?.unbindAll()
        cameraPreviewUseCase = null 
        _cameraSurfaceProvider.value = null
        Log.d(TAG, "Camera preview stopped and unbound.")
    }

    fun switchCamera(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        val currentState = _videoState.value
        if (currentState !is VideoScreenState.Connected || !currentState.isCameraOn) {
            Log.w(TAG, "Camera is not on or not connected. Cannot switch camera.")
            return
        }

        val provider = cameraProvider ?: run {
            Log.e(TAG, "CameraProvider not available when trying to switch camera.")
            if (cameraProviderFuture?.isDone == true) {
                try {
                    cameraProvider = cameraProviderFuture?.get()
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to get ProcessCameraProvider for switchCamera", e)
                }
            }
            if (cameraProvider == null) {
                viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("Camera provider not ready. Cannot switch camera.")) }
                return
            }
            cameraProvider!!
        }

        currentLensFacing = if (currentLensFacing == CameraSelector.LENS_FACING_FRONT) {
            CameraSelector.LENS_FACING_BACK
        } else {
            CameraSelector.LENS_FACING_FRONT
        }
        Log.d(TAG, "Switching camera to lens facing: $currentLensFacing")

        val newCameraSelector = CameraSelector.Builder().requireLensFacing(currentLensFacing).build()

        try {
            provider.unbindAll() 

            if (cameraPreviewUseCase == null) { 
                cameraPreviewUseCase = Preview.Builder().build()
                Log.w(TAG, "cameraPreviewUseCase was null, re-initialized for switchCamera.")
            }
            
            cameraPreviewUseCase?.setSurfaceProvider(previewView.surfaceProvider)

            Log.d(TAG, "Re-binding camera preview to lifecycle with new selector: $newCameraSelector")
            provider.bindToLifecycle(
                lifecycleOwner,
                newCameraSelector,
                cameraPreviewUseCase
            )
            Log.d(TAG, "Camera switched and preview re-bound successfully.")
        } catch (exc: Exception) {
            Log.e(TAG, "Use case re-binding failed for camera switch", exc)
            currentLensFacing = if (currentLensFacing == CameraSelector.LENS_FACING_FRONT) {
                CameraSelector.LENS_FACING_BACK
            } else {
                CameraSelector.LENS_FACING_FRONT
            }
            viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("Failed to switch camera: ${exc.message}")) }
        }
    }

    fun onMicToggle() {
        val currentState = _videoState.value
        if (currentState is VideoScreenState.Connected) {
            val newMicState = !currentState.isMicOn
            viewModelScope.launch {
                val result = toggleMicUseCase(newMicState)
                 result.fold(
                    onSuccess = {
                        _videoState.update {
                            if (it is VideoScreenState.Connected) it.copy(isMicOn = newMicState) else it
                        }
                        Log.d(TAG, "Mic toggled to $newMicState (simulated success)")
                    },
                    onFailure = { exception ->
                        _videoState.update {
                            if (it is VideoScreenState.Connected) it.copy(isMicOn = currentState.isMicOn) else it
                        }
                        viewModelScope.launch { _uiEvents.emit(VideoUiEvent.ShowSnackbar("Failed to toggle mic: ${exception.message}")) }
                        Log.e(TAG, "Mic toggle failed", exception)
                    }
                )
            }
        }
    }

    fun onDeafenToggle() {
        _videoState.update {
            if (it is VideoScreenState.Connected) {
                val newDeafenState = !it.isDeafened
                var newMicState = it.isMicOn

                if (newDeafenState) { 
                    if (it.isMicOn) { 
                        newMicState = false
                        viewModelScope.launch { 
                            toggleMicUseCase(false).onFailure {
                                Log.e(TAG, "Failed to auto-mute mic when deafening", it)
                                _uiEvents.emit(VideoUiEvent.ShowSnackbar("Failed to auto-mute mic: ${it.message}"))
                            }
                        }
                    }
                } 
                Log.d(TAG, "Deafen toggled to $newDeafenState, Mic state is now $newMicState")
                it.copy(isDeafened = newDeafenState, isMicOn = newMicState)
            } else {
                it
            }
        }
    }

    fun onScreenShareToggle() {
        val currentState = _videoState.value
        if (currentState is VideoScreenState.Connected) {
            val newProposedScreenShareState = !currentState.isScreenSharing
            viewModelScope.launch {
                if (newProposedScreenShareState) {
                    val someoneAlreadySharing = currentState.participants.any { it.isSharingScreen && it.userId != userRepository.getCurrentUserId() }
                    if (someoneAlreadySharing) {
                        _uiEvents.emit(VideoUiEvent.ShowSnackbar("Cannot share: Another user is already sharing."))
                        return@launch
                    }
                    _uiEvents.emit(VideoUiEvent.RequestMediaProjectionPermission)
                } else {
                    val result = toggleScreenShareUseCase(false)
                    result.fold(
                        onSuccess = {
                            _videoState.update {
                                if (it is VideoScreenState.Connected) it.copy(isScreenSharing = false) else it
                            }
                            _uiEvents.emit(VideoUiEvent.StopScreenCaptureService)
                        },
                        onFailure = { exception ->
                             _uiEvents.emit(VideoUiEvent.ShowSnackbar(exception.message ?: "Error stopping screen share"))
                        }
                    )
                }
            }
        }
    }

    fun startScreenCaptureFlow(resultCode: Int, data: Intent) {
        viewModelScope.launch {
            val result = toggleScreenShareUseCase(true)
            result.fold(
                onSuccess = {
                    _videoState.update {
                        if (it is VideoScreenState.Connected) it.copy(isScreenSharing = true) else it
                    }
                    _uiEvents.emit(VideoUiEvent.StartScreenCaptureService(resultCode, data))
                },
                onFailure = { exception ->
                    _videoState.update {
                         if (it is VideoScreenState.Connected) it.copy(isScreenSharing = false) else it
                    }
                    _uiEvents.emit(VideoUiEvent.ShowSnackbar(exception.message ?: "Error starting screen share"))
                }
            )
        }
    }

    fun onLeaveVideoCall() {
        videoSessionObserverJob?.cancel()
        videoSessionObserverJob = null
        currentActiveVideoChannelId = null
        
        viewModelScope.launch {
            // Check if currently sharing screen and emit event to stop it
            if ((_videoState.value as? VideoScreenState.Connected)?.isScreenSharing == true) {
                Log.d(TAG, "Leaving call while screen sharing, emitting StopScreenCaptureService event.")
                _uiEvents.emit(VideoUiEvent.StopScreenCaptureService)
            }
            stopCameraPreview() 
            val result = leaveVideoCallUseCase()
            result.fold(
                onSuccess = {
                    _videoState.value = VideoScreenState.Idle
                },
                onFailure = { exception ->
                    _videoState.value = VideoScreenState.Idle 
                     _uiEvents.emit(VideoUiEvent.ShowSnackbar(exception.message ?: "Error leaving call"))
                }
            )
        }
    }

    fun getLocalUserId(): String? { 
        return userRepository.getCurrentUserId()
    }

    private fun releaseCameraResources() {
        cameraProvider?.unbindAll()
        cameraPreviewUseCase = null
        _cameraSurfaceProvider.value = null
        Log.d(TAG, "Camera resources released.")
    }

    override fun onCleared() {
        super.onCleared()
        videoSessionObserverJob?.cancel()
        videoSessionObserverJob = null
        releaseCameraResources()
        viewModelScope.launch { 
             // Ensure screen capture service is stopped if ViewModel is cleared while sharing
             if ((_videoState.value as? VideoScreenState.Connected)?.isScreenSharing == true) {
                Log.d(TAG, "ViewModel cleared while screen sharing, emitting StopScreenCaptureService event.")
                _uiEvents.emit(VideoUiEvent.StopScreenCaptureService)
            }
        }
    }

    fun setLocalUserScreenSharing(isSharing: Boolean) {
        _videoState.update { state ->
            if (state is VideoScreenState.Connected) {
                val localUserId = getLocalUserId()
                val updatedParticipants = state.participants.map { participant ->
                    if (participant.userId == localUserId) {
                        participant.copy(isSharingScreen = isSharing)
                    } else {
                        participant
                    }
                }
                state.copy(participants = updatedParticipants, isScreenSharing = isSharing)
            } else {
                state
            }
        }
    }
}

sealed interface VideoScreenState {
    object Idle : VideoScreenState
    object Loading : VideoScreenState 
    object Connecting : VideoScreenState 
    data class Connected(
        val participants: List<User>,
        val isCameraOn: Boolean,
        val isMicOn: Boolean, 
        val isDeafened: Boolean, 
        val isScreenSharing: Boolean
    ) : VideoScreenState
    data class Error(val message: String) : VideoScreenState
}