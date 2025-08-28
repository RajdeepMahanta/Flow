package com.rajdeep.flow.data.repository

import android.util.Log
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.domain.model.VideoSessionResult
import com.rajdeep.flow.domain.repository.VideoCallRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class FakeVideoCallRepository @Inject constructor() : VideoCallRepository {

    private val TAG = "FakeVideoCallRepo"
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var simulationJob: Job? = null

    private val _currentVideoSession = MutableStateFlow<VideoSessionResult?>(null)
    private var currentUserId: String? = null
    private var participantCounter = 0 // To generate unique IDs for simulated users

    override suspend fun joinCall(channelId: String, userId: String): Result<VideoSessionResult> {
        Log.d(TAG, "joinCall called for channel: $channelId, user: $userId")
        delay(1500) // Simulate network delay
        currentUserId = userId
        participantCounter = 0 // Reset counter on new join

        return if (Random.nextBoolean() || true) { 
            val initialParticipants = mutableListOf(
                User(
                    userId = userId, 
                    username = "You (VideoRepo)", 
                    email = "", 
                    avatarUrl = "", 
                    status = "", 
                    isCameraOn = false, // Default camera to OFF for local user on join
                    isMicOn = true, 
                    isSpeaking = false, 
                    isSharingScreen = false,
                    isDeafened = false
                ) 
            )
            // Add a couple of initial remote participants
            repeat(2) {
                val newParticipantId = "video_user_repo_${++participantCounter}"
                initialParticipants.add(User(
                    userId = newParticipantId, 
                    username = "VideoUser ${participantCounter}", 
                    email = "", 
                    avatarUrl = "", 
                    status = "", 
                    isCameraOn = Random.nextBoolean(),
                    isMicOn = true, 
                    isSpeaking = false,
                    isSharingScreen = false,
                    isDeafened = false
                ))
            }
            
            val sessionResult = VideoSessionResult(participants = initialParticipants)
            _currentVideoSession.value = sessionResult
            Log.d(TAG, "Join video call successful. Initial participants: ${initialParticipants.size}. Starting simulation.")
            startVideoSessionSimulation(channelId)
            Result.success(sessionResult)
        } else {
            Log.e(TAG, "Join video call failed for channel $channelId")
            Result.failure(Exception("FakeRepo error: Could not join video call for channel $channelId"))
        }
    }

    override fun observeVideoSessionUpdates(channelId: String): Flow<VideoSessionResult> {
        Log.d(TAG, "observeVideoSessionUpdates called for channel: $channelId")
        return _currentVideoSession.asStateFlow().filterNotNull()
    }

    private fun startVideoSessionSimulation(channelId: String) {
        simulationJob?.cancel()
        simulationJob = coroutineScope.launch {
            while (isActive) {
                delay(Random.nextLong(3000, 6000))
                _currentVideoSession.value?.let { currentSession ->
                    var mutableParticipants = currentSession.participants.toMutableList()
                    val eventType = Random.nextInt(7) // 0:Add, 1:Remove, 2:ToggleCam, 3:ToggleSpeak, 4:ToggleRemoteScreenShare, 5:ToggleRemoteMic, 6:ToggleRemoteDeafen

                    when (eventType) {
                        0 -> { // Add a participant
                            if (mutableParticipants.size < 5) {
                                val newParticipantId = "video_user_repo_${++participantCounter}"
                                val newUser = User(
                                    userId = newParticipantId, 
                                    username = "VideoUser ${participantCounter}", 
                                    email = "", 
                                    avatarUrl = "", 
                                    status = "", 
                                    isCameraOn = Random.nextBoolean(),
                                    isMicOn = true, 
                                    isSpeaking = false,
                                    isSharingScreen = false,
                                    isDeafened = false
                                )
                                mutableParticipants.add(newUser)
                                _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                Log.d(TAG, "Simulated: ${newUser.username} joined. Total: ${mutableParticipants.size}")
                            }
                        }
                        1 -> { // Remove a participant (not the local user)
                            val remoteParticipantsList = mutableParticipants.filter { it.userId != currentUserId }
                            if (remoteParticipantsList.isNotEmpty() && mutableParticipants.size > 1) {
                                val participantToRemove = remoteParticipantsList.random()
                                mutableParticipants.remove(participantToRemove)
                                _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                Log.d(TAG, "Simulated: ${participantToRemove.username} left. Total: ${mutableParticipants.size}")
                            }
                        }
                        2 -> { // Toggle a remote participant's camera
                            val remoteParticipantsList = mutableParticipants.filter { it.userId != currentUserId }
                            if (remoteParticipantsList.isNotEmpty()) {
                                val participantToUpdate = remoteParticipantsList.random()
                                val participantIndex = mutableParticipants.indexOfFirst { it.userId == participantToUpdate.userId }
                                if (participantIndex != -1) {
                                    mutableParticipants[participantIndex] = participantToUpdate.copy(isCameraOn = !participantToUpdate.isCameraOn)
                                    _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                    Log.d(TAG, "Simulated: ${mutableParticipants[participantIndex].username} camera toggled to ${mutableParticipants[participantIndex].isCameraOn}.")
                                }
                            }
                        }
                        3 -> { // Toggle any participant's speaking status
                            if (mutableParticipants.isNotEmpty()) {
                                val participantToUpdate = mutableParticipants.random()
                                val participantIndex = mutableParticipants.indexOfFirst { it.userId == participantToUpdate.userId }
                                if (participantIndex != -1) {
                                    mutableParticipants[participantIndex] = participantToUpdate.copy(isSpeaking = !participantToUpdate.isSpeaking)
                                    _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                    Log.d(TAG, "Simulated: ${mutableParticipants[participantIndex].username} speaking status toggled to ${mutableParticipants[participantIndex].isSpeaking}.")
                                }
                            }
                        }
                        4 -> { // Simulate Toggle Remote Screen Share (respecting one-sharer rule)
                            val remoteParticipantsList = mutableParticipants.filter { it.userId != currentUserId }
                            if (remoteParticipantsList.isNotEmpty()) {
                                val candidateSharer = remoteParticipantsList.random()
                                val candidateIsCurrentlySharing = candidateSharer.isSharingScreen
                                val someoneElseIsSharing = mutableParticipants.any { it.userId != candidateSharer.userId && it.isSharingScreen }

                                if (candidateIsCurrentlySharing) {
                                    val sharerIndex = mutableParticipants.indexOfFirst { it.userId == candidateSharer.userId }
                                    if (sharerIndex != -1) {
                                        mutableParticipants[sharerIndex] = candidateSharer.copy(isSharingScreen = false)
                                        _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                        Log.d(TAG, "Simulated: Remote ${candidateSharer.username} stopped screen sharing.")
                                    }
                                } else {
                                    if (!someoneElseIsSharing) {
                                        val listWithNewSharer = mutableParticipants.map {
                                            if (it.userId == candidateSharer.userId) {
                                                it.copy(isSharingScreen = true)
                                            } else {
                                                it.copy(isSharingScreen = false) 
                                            }
                                        }
                                        _currentVideoSession.value = currentSession.copy(participants = listWithNewSharer)
                                        Log.d(TAG, "Simulated: Remote ${candidateSharer.username} started screen sharing.")
                                    } else {
                                        Log.d(TAG, "Simulated: Remote ${candidateSharer.username} wants to share, but someone else is already sharing. No change.")
                                    }
                                }
                            }
                        }
                        5 -> { // Toggle a remote participant's mic status
                            val remoteParticipantsList = mutableParticipants.filter { it.userId != currentUserId }
                            if (remoteParticipantsList.isNotEmpty()) {
                                val participantToUpdate = remoteParticipantsList.random()
                                val participantIndex = mutableParticipants.indexOfFirst { it.userId == participantToUpdate.userId }
                                if (participantIndex != -1) {
                                    mutableParticipants[participantIndex] = participantToUpdate.copy(isMicOn = !participantToUpdate.isMicOn)
                                    _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                    Log.d(TAG, "Simulated: ${mutableParticipants[participantIndex].username} mic toggled to ${mutableParticipants[participantIndex].isMicOn}.")
                                }
                            }
                        }
                        6 -> { // Toggle a remote participant's deafen status
                            val remoteParticipantsList = mutableParticipants.filter { it.userId != currentUserId }
                            if (remoteParticipantsList.isNotEmpty()) {
                                val participantToUpdate = remoteParticipantsList.random()
                                val participantIndex = mutableParticipants.indexOfFirst { it.userId == participantToUpdate.userId }
                                if (participantIndex != -1) {
                                    mutableParticipants[participantIndex] = participantToUpdate.copy(isDeafened = !participantToUpdate.isDeafened)
                                    _currentVideoSession.value = currentSession.copy(participants = mutableParticipants)
                                    Log.d(TAG, "Simulated: ${mutableParticipants[participantIndex].username} deafen toggled to ${mutableParticipants[participantIndex].isDeafened}.")
                                }
                            }
                        }
                    }
                }
            }
        }
        Log.d(TAG, "Video session simulation started for channel $channelId")
    }

    override suspend fun leaveCall(): Result<Unit> {
        Log.d(TAG, "leaveCall called")
        delay(500)
        simulationJob?.cancel()
        simulationJob = null
        _currentVideoSession.value = null
        currentUserId = null
        Log.d(TAG, "Left video call successfully, simulation stopped.")
        return Result.success(Unit)
    }

    override suspend fun toggleCamera(isCameraOn: Boolean): Result<Unit> {
        delay(100)
        _currentVideoSession.value?.let { session ->
            currentUserId?.let { localUserId ->
                val userIndex = session.participants.indexOfFirst { it.userId == localUserId }
                if (userIndex != -1) {
                    val updatedParticipants = session.participants.toMutableList()
                    updatedParticipants[userIndex] = updatedParticipants[userIndex].copy(isCameraOn = isCameraOn)
                    _currentVideoSession.value = session.copy(participants = updatedParticipants)
                    Log.d(TAG, "toggleCamera (local) for $localUserId to $isCameraOn: success, updated session.")
                    return Result.success(Unit)
                }
            }
        }
        Log.w(TAG, "toggleCamera (local) to $isCameraOn: failed to update session or no session.")
        return Result.failure(Exception("FakeRepo error: Could not update local camera state for $currentUserId"))
    }

    override suspend fun toggleMic(isMicOn: Boolean): Result<Unit> {
        delay(100) // Simulate network delay
        _currentVideoSession.value?.let { session ->
            currentUserId?.let { localUserId ->
                val userIndex = session.participants.indexOfFirst { it.userId == localUserId }
                if (userIndex != -1) {
                    val updatedParticipants = session.participants.toMutableList()
                    updatedParticipants[userIndex] = updatedParticipants[userIndex].copy(isMicOn = isMicOn)
                    _currentVideoSession.value = session.copy(participants = updatedParticipants)
                    Log.d(TAG, "toggleMic (local) for $localUserId to $isMicOn: success, updated session.")
                    return Result.success(Unit)
                }
            }
        }
        Log.w(TAG, "toggleMic (local) to $isMicOn: failed to update session or no session for $currentUserId.")
        return Result.failure(Exception("FakeRepo error: Could not update local mic state for $currentUserId"))
    }

    override suspend fun toggleScreenShare(isScreenSharing: Boolean): Result<Unit> {
        delay(100)
        _currentVideoSession.value?.let { session ->
            currentUserId?.let { localUserId ->
                val currentParticipants = session.participants.toList()
                if (isScreenSharing) {
                    // Starting screen share: explicitly preserve the local user's current camera state.
                    val localUserFromSession = currentParticipants.find { it.userId == localUserId }
                    val previousCameraState = localUserFromSession?.isCameraOn ?: false // Default to false if user somehow not found or camera state is null

                    val updatedParticipants = currentParticipants.map { participant ->
                        if (participant.userId == localUserId) {
                            participant.copy(
                                isSharingScreen = true,
                                isCameraOn = previousCameraState // Explicitly use the camera state from before this screen share toggle
                            )
                        } else {
                            // Ensure other users are not screen sharing, preserve their camera state
                            participant.copy(isSharingScreen = false)
                        }
                    }
                    _currentVideoSession.value = session.copy(participants = updatedParticipants)
                    Log.d(TAG, "toggleScreenShare (local) for $localUserId to TRUE: success. Camera state maintained as $previousCameraState.")
                    return Result.success(Unit)
                } else {
                    // Stopping screen share
                    val userIndex = currentParticipants.indexOfFirst { it.userId == localUserId }
                    if (userIndex != -1) {
                        val updatedParticipants = currentParticipants.toMutableList()
                        // When stopping, camera state is naturally preserved by .copy() unless it was modified above
                        updatedParticipants[userIndex] = updatedParticipants[userIndex].copy(isSharingScreen = false)
                        _currentVideoSession.value = session.copy(participants = updatedParticipants)
                        Log.d(TAG, "toggleScreenShare (local) for $localUserId to FALSE: success, updated session in repo.")
                        return Result.success(Unit)
                    }
                }
            }
        }
        Log.w(TAG, "toggleScreenShare (local) to $isScreenSharing: failed to update session in repo for $currentUserId.")
        return Result.failure(Exception("FakeRepo error: Could not update local screen share state for $currentUserId"))
    }
}
