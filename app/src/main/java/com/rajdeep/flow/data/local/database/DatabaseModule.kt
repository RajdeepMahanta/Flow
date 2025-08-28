package com.rajdeep.flow.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rajdeep.flow.data.local.AppDatabase // Added import
import com.rajdeep.flow.data.local.dao.AttachmentDao
import com.rajdeep.flow.data.local.dao.ChannelDao
import com.rajdeep.flow.data.local.dao.MessageDao
import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.dao.UserDao
import com.rajdeep.flow.data.local.dao.VoiceSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executors
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase { // Changed FlowDatabase to AppDatabase
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java, // Changed FlowDatabase to AppDatabase
            "flow_database"
        )
        .fallbackToDestructiveMigration()
        .setQueryCallback(
            { sqlQuery, bindArgs ->
                android.util.Log.d("DatabaseQuery", "SQL: $sqlQuery")
            },
            Executors.newSingleThreadExecutor()
        )
        .build()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideUserDao(database: AppDatabase): UserDao { // Changed FlowDatabase to AppDatabase
        return database.userDao()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideServerDao(database: AppDatabase): ServerDao { // Changed FlowDatabase to AppDatabase
        return database.serverDao()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideChannelDao(database: AppDatabase): ChannelDao { // Changed FlowDatabase to AppDatabase
        return database.channelDao()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideMessageDao(database: AppDatabase): MessageDao { // Changed FlowDatabase to AppDatabase
        return database.messageDao()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideVoiceSessionDao(database: AppDatabase): VoiceSessionDao { // Changed FlowDatabase to AppDatabase
        return database.voiceSessionDao()
    }

    @Provides
    @Singleton // Added Singleton
    fun provideAttachmentDao(database: AppDatabase): AttachmentDao { // Changed FlowDatabase to AppDatabase
        return database.attachmentDao()
    }
}
