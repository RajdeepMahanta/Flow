package com.rajdeep.flow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.rajdeep.flow.domain.model.Server
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for handling the global state of the main application screen.
 *
 * @HiltViewModel annotation marks this class for injection by Hilt.
 */
@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    private val _mainState = MutableStateFlow<MainScreenState>(MainScreenState.Home)
    val mainState = _mainState.asStateFlow()

    /**
     * Updates the main screen state to navigate to a specific destination.
     * @param destination The destination to navigate to.
     */
    fun onNavigate(destination: MainScreenState) {
        _mainState.value = destination
    }
}

/**
 * A sealed interface to represent the different states or destinations of the main screen UI.
 * This can be used to drive navigation within the app's main container.
 */
sealed interface MainScreenState {
    object Home : MainScreenState
    data class ServerView(val server: Server) : MainScreenState
    object Profile : MainScreenState
    object Settings : MainScreenState
}
