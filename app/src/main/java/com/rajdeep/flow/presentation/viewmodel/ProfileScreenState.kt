package com.rajdeep.flow.presentation.viewmodel

import com.rajdeep.flow.domain.model.User

sealed class ProfileScreenState {
    object Loading : ProfileScreenState()
    data class Success(val user: User) : ProfileScreenState()
    data class Error(val message: String) : ProfileScreenState()
    object Idle : ProfileScreenState() // Added an Idle state, useful as an initial state
}
