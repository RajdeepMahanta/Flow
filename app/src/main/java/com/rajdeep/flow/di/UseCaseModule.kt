package com.rajdeep.flow.di

import com.rajdeep.flow.domain.usecase.video.FakeJoinVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.FakeLeaveVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.FakeToggleCameraUseCase
import com.rajdeep.flow.domain.usecase.video.FakeToggleScreenShareUseCase
import com.rajdeep.flow.domain.usecase.video.JoinVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.LeaveVideoCallUseCase
import com.rajdeep.flow.domain.usecase.video.ToggleCameraUseCase
import com.rajdeep.flow.domain.usecase.video.ToggleScreenShareUseCase
import com.rajdeep.flow.domain.usecase.voice.FakeLeaveVoiceChannelUseCase
import com.rajdeep.flow.domain.usecase.voice.FakeToggleDeafenUseCase
import com.rajdeep.flow.domain.usecase.voice.FakeToggleMuteUseCase
import com.rajdeep.flow.domain.usecase.voice.LeaveVoiceChannelUseCase
import com.rajdeep.flow.domain.usecase.voice.ToggleDeafenUseCase
import com.rajdeep.flow.domain.usecase.voice.ToggleMuteUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class) // Use cases are typically scoped to ViewModels
abstract class UseCaseModule {

    // Video Use Cases
    @Binds
    @ViewModelScoped
    abstract fun bindJoinVideoCallUseCase(
        fakeJoinVideoCallUseCase: FakeJoinVideoCallUseCase
    ): JoinVideoCallUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindLeaveVideoCallUseCase(
        fakeLeaveVideoCallUseCase: FakeLeaveVideoCallUseCase
    ): LeaveVideoCallUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindToggleCameraUseCase(
        fakeToggleCameraUseCase: FakeToggleCameraUseCase
    ): ToggleCameraUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindToggleScreenShareUseCase(
        fakeToggleScreenShareUseCase: FakeToggleScreenShareUseCase
    ): ToggleScreenShareUseCase

    // Voice Use Cases
    @Binds
    @ViewModelScoped
    abstract fun bindLeaveVoiceChannelUseCase(
        fakeLeaveVoiceChannelUseCase: FakeLeaveVoiceChannelUseCase
    ): LeaveVoiceChannelUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindToggleMuteUseCase(
        fakeToggleMuteUseCase: FakeToggleMuteUseCase
    ): ToggleMuteUseCase

    @Binds
    @ViewModelScoped
    abstract fun bindToggleDeafenUseCase(
        fakeToggleDeafenUseCase: FakeToggleDeafenUseCase
    ): ToggleDeafenUseCase
}
