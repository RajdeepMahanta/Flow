package com.rajdeep.flow.domain.model

/**
 * Represents a User in the domain layer.
 *
 * This is a clean data class, free from any platform-specific annotations like @Entity
 * or @PropertyName. It represents the pure business object of a "User".
 *
 * The Use Cases and Presentation (UI) layers will interact with this model directly.
 * This decouples them from the implementation details of the data layer (how the data
 * is stored or fetched).
 *
 * @param userId The unique identifier for the user.
 * @param username The user's display name.
 * @param avatarUrl An optional URL for the user's profile picture.
 * @param status The user's current presence status (e.g., "Online", "Offline").
 * @param email The user's email address.
 * @param isCameraOn Indicates if the user's camera is currently on (relevant for video contexts).
 * @param isSpeaking Indicates if the user is currently speaking (relevant for voice/video contexts).
 * @param isSharingScreen Indicates if the user is currently sharing their screen.
 * @param isMicOn Indicates if the user's microphone is currently on.
 * @param isDeafened Indicates if the user has deafened their audio output.
 */
data class User(
    val userId: String,
    val username: String,
    val avatarUrl: String?,
    val status: String,
    val email: String,
    val isCameraOn: Boolean = true, // Default to true
    val isSpeaking: Boolean = false, // Default to false
    val isSharingScreen: Boolean = false, // Default to false
    val isMicOn: Boolean = true, // Default to true
    val isDeafened: Boolean = false // Default to false
)
