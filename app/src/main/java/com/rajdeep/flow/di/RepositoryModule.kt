package com.rajdeep.flow.di

import com.rajdeep.flow.data.repository.ChannelRepositoryImpl
import com.rajdeep.flow.data.repository.FakeVideoCallRepository // Import Fake Video Repo
import com.rajdeep.flow.data.repository.FakeVoiceChannelRepository
import com.rajdeep.flow.data.repository.MediaRepositoryImpl
import com.rajdeep.flow.data.repository.MessageRepositoryImpl
import com.rajdeep.flow.data.repository.NotificationRepositoryImpl
import com.rajdeep.flow.data.repository.ServerRepositoryImpl
import com.rajdeep.flow.data.repository.StorageRepositoryImpl
import com.rajdeep.flow.data.repository.UserRepositoryImpl
import com.rajdeep.flow.domain.repository.ChannelRepository
import com.rajdeep.flow.domain.repository.MediaRepository
import com.rajdeep.flow.domain.repository.MessageRepository
import com.rajdeep.flow.domain.repository.NotificationRepository
import com.rajdeep.flow.domain.repository.ServerRepository
import com.rajdeep.flow.domain.repository.StorageRepository
import com.rajdeep.flow.domain.repository.UserRepository
import com.rajdeep.flow.domain.repository.VideoCallRepository // Import Video Repo Interface
import com.rajdeep.flow.domain.repository.VoiceChannelRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindServerRepository(
        serverRepositoryImpl: ServerRepositoryImpl
    ): ServerRepository

    @Binds
    @Singleton
    abstract fun bindChannelRepository(
        channelRepositoryImpl: ChannelRepositoryImpl
    ): ChannelRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        messageRepositoryImpl: MessageRepositoryImpl
    ): MessageRepository

    @Binds
    @Singleton
    abstract fun bindMediaRepository(
        mediaRepositoryImpl: MediaRepositoryImpl
    ): MediaRepository

    @Binds
    @Singleton
    abstract fun bindStorageRepository(
        storageRepositoryImpl: StorageRepositoryImpl
    ): StorageRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindVoiceChannelRepository(
        fakeVoiceChannelRepository: FakeVoiceChannelRepository
    ): VoiceChannelRepository

    // New binding for VideoCallRepository
    @Binds
    @Singleton
    abstract fun bindVideoCallRepository(
        fakeVideoCallRepository: FakeVideoCallRepository
    ): VideoCallRepository
}
