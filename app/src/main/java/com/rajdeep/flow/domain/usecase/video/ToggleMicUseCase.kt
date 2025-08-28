package com.rajdeep.flow.domain.usecase.video

import com.rajdeep.flow.domain.repository.VideoCallRepository
import javax.inject.Inject

class ToggleMicUseCase @Inject constructor(
    private val videoCallRepository: VideoCallRepository
) {
    suspend operator fun invoke(isMicOn: Boolean): Result<Unit> {
        return videoCallRepository.toggleMic(isMicOn)
    }
}
