package com.rajdeep.flow.domain.model

/**
 * Represents the result of successfully joining a video session.
 *
 * @param participants The list of users currently in the video session.
 */
data class VideoSessionResult(
    val participants: List<User>
    // Could also include other session details like sessionId, etc.
)
