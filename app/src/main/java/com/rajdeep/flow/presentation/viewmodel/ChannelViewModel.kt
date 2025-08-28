package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rajdeep.flow.domain.model.Channel
import com.rajdeep.flow.domain.usecase.channel.GetChannelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChannelViewModel @Inject constructor(
    private val getChannelsUseCase: GetChannelsUseCase
) : ViewModel() {

    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentServerId: String? = null
    private var channelCollectionJob: Job? = null

    /**
     * Loads channels for a specific server with improved reliability across Android versions
     */
    fun loadChannelsForServer(serverId: String) {
        // Always cancel previous job and start fresh
        channelCollectionJob?.cancel()
        currentServerId = serverId
        _isLoading.value = true
        android.util.Log.d("ChannelViewModel", "Loading channels for server: $serverId")

        channelCollectionJob = viewModelScope.launch {
            try {
                // ALWAYS refresh from Firebase first to ensure we get latest data
                android.util.Log.d("ChannelViewModel", "Refreshing channels from Firebase...")
                getChannelsUseCase.refresh(serverId)
                android.util.Log.d("ChannelViewModel", "Firebase refresh completed")

                // Now collect from the flow (which should have updated data after refresh)
                val channelFlow = getChannelsUseCase(serverId)

                channelFlow
                    .catch { error ->
                        android.util.Log.e("ChannelViewModel", "Error in channel flow: ${error.message}", error)
                        _channels.value = emptyList()
                        _isLoading.value = false
                    }
                    .collectLatest { channelList ->
                        android.util.Log.d("ChannelViewModel", "Received ${channelList.size} channels: ${channelList.map { "${it.name} (${it.type})" }}")
                        _channels.value = channelList
                        _isLoading.value = false
                    }

            } catch (e: Exception) {
                android.util.Log.e("ChannelViewModel", "Failed to load channels: ${e.message}", e)
                _channels.value = emptyList()
                _isLoading.value = false
            }
        }
    }

    /**
     * Forces a refresh of channels for the current server
     */
    fun refreshChannels() {
        currentServerId?.let { serverId ->
            android.util.Log.d("ChannelViewModel", "Force refreshing channels for server: $serverId")
            // Clear current state and reload
            clearChannels()
            loadChannelsForServer(serverId)
        }
    }

    /**
     * Clears the current channel list and cancels any ongoing operations
     */
    fun clearChannels() {
        android.util.Log.d("ChannelViewModel", "Clearing channels")
        channelCollectionJob?.cancel()
        channelCollectionJob = null
        currentServerId = null
        _channels.value = emptyList()
        _isLoading.value = false
    }

    override fun onCleared() {
        super.onCleared()
        channelCollectionJob?.cancel()
    }
}
