package com.rajdeep.flow.data.repository

import android.util.Log
import com.rajdeep.flow.domain.model.VoiceParticipant
import com.rajdeep.flow.domain.model.VoiceSession
import com.rajdeep.flow.domain.repository.VoiceChannelRepository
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

@Singleton // Good practice for fake repositories too if they hold state
class FakeVoiceChannelRepository @Inject constructor() : VoiceChannelRepository {

    private val TAG = "FakeVoiceChannelRepo"
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var simulationJob: Job? = null

    private val _currentSession = MutableStateFlow<VoiceSession?>(null)
    private var currentUserId: String? = null // To identify the local user in the session

    override suspend fun joinChannel(serverId: String, channelId: String, userId: String): Result<VoiceSession> {
        Log.d(TAG, "joinChannel called for server: $serverId, channel: $channelId, user: $userId")
        delay(1000) // Simulate network delay
        currentUserId = userId // Store current user for updates

        return if (Random.nextBoolean() || true) { // Increased success chance for testing updates
            val mockParticipants = mutableListOf(
                VoiceParticipant(id = userId, username = "You (Repo)", isMuted = false, isDeafened = false, isSpeaking = false, avatarUrl = null),
                VoiceParticipant(id = "voice_user_repo_2", username = "Alice (Repo)", isMuted = Random.nextBoolean(), isDeafened = Random.nextBoolean(), isSpeaking = false, avatarUrl = null),
                VoiceParticipant(id = "voice_user_repo_3", username = "Bob (Repo)", isMuted = Random.nextBoolean(), isDeafened = false, isSpeaking = false, avatarUrl = null)
            )
            val session = VoiceSession(channelId = channelId, participants = mockParticipants)
            _currentSession.value = session
            Log.d(TAG, "Join successful, session created. Starting simulation.")
            startSessionSimulation(channelId)
            Result.success(session)
        } else {
            Log.e(TAG, "Join failed for channel $channelId")
            Result.failure(Exception("FakeRepo error: Could not join voice channel $channelId"))
        }
    }

    override fun observeVoiceSessionUpdates(channelId: String): Flow<VoiceSession> {
        Log.d(TAG, "observeVoiceSessionUpdates called for channel: $channelId")
        return _currentSession.asStateFlow().filterNotNull()
    }

    private fun startSessionSimulation(channelId: String) {
        simulationJob?.cancel() // Cancel previous simulation if any
        simulationJob = coroutineScope.launch {
            while (isActive) {
                delay(Random.nextLong(2000, 5000)) // Simulate random updates
                _currentSession.value?.let { currentSession ->
                    if (currentSession.participants.isNotEmpty()) {
                        val randomIndex = Random.nextInt(currentSession.participants.size)
                        val participantToUpdate = currentSession.participants[randomIndex]
                        val updatedParticipant = participantToUpdate.copy(isSpeaking = !participantToUpdate.isSpeaking)
                        
                        val updatedParticipants = currentSession.participants.toMutableList()
                        updatedParticipants[randomIndex] = updatedParticipant
                        
                        _currentSession.value = currentSession.copy(participants = updatedParticipants)
                        Log.d(TAG, "Simulated update: ${updatedParticipant.username} speaking: ${updatedParticipant.isSpeaking}")
                    }
                }
            }
        }
        Log.d(TAG, "Session simulation started for channel $channelId")
    }

    override suspend fun leaveChannel(): Result<Unit> {
        Log.d(TAG, "leaveChannel called")
        delay(300)
        return if (Random.nextBoolean() || true) {
            simulationJob?.cancel()
            simulationJob = null
            _currentSession.value = null
            currentUserId = null
            Log.d(TAG, "Left channel successfully, simulation stopped.")
            Result.success(Unit)
        } else {
            Log.e(TAG, "Leave channel failed")
            Result.failure(Exception("FakeRepo error: Could not leave voice channel"))
        }
    }

    override suspend fun toggleMute(isMuted: Boolean): Result<Unit> {
        delay(100)
        _currentSession.value?.let { session ->
            val userIndex = session.participants.indexOfFirst { it.id == currentUserId }
            if (userIndex != -1) {
                val updatedParticipants = session.participants.toMutableList()
                val userToUpdate = updatedParticipants[userIndex]
                updatedParticipants[userIndex] = userToUpdate.copy(isMuted = isMuted)
                _currentSession.value = session.copy(participants = updatedParticipants)
                Log.d(TAG, "toggleMute for $currentUserId to $isMuted. Success.")
                return Result.success(Unit)
            }
        }
        Log.e(TAG, "toggleMute failed: session or user $currentUserId not found.")
        return Result.failure(Exception("FakeRepo error: User not found in session to toggle mute"))
    }

    override suspend fun toggleDeafen(isDeafened: Boolean): Result<Unit> {
        delay(100)
        _currentSession.value?.let { session ->
            val userIndex = session.participants.indexOfFirst { it.id == currentUserId }
            if (userIndex != -1) {
                val updatedParticipants = session.participants.toMutableList()
                val userToUpdate = updatedParticipants[userIndex]
                // If deafening, also mute. If un-deafening, restore previous mute state (or simple unmute for fake)
                val newMuteState = if (isDeafened) true else userToUpdate.isMuted // Simplified: deafen mutes
                updatedParticipants[userIndex] = userToUpdate.copy(isDeafened = isDeafened, isMuted = newMuteState)
                _currentSession.value = session.copy(participants = updatedParticipants)
                Log.d(TAG, "toggleDeafen for $currentUserId to $isDeafened. Success.")
                return Result.success(Unit)
            }
        }
        Log.e(TAG, "toggleDeafen failed: session or user $currentUserId not found.")
        return Result.failure(Exception("FakeRepo error: User not found in session to toggle deafen"))
    }
}
