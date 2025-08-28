package com.rajdeep.flow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rajdeep.flow.data.local.dao.AttachmentDao
import com.rajdeep.flow.data.local.dao.ChannelDao
import com.rajdeep.flow.data.local.dao.MessageDao
import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.dao.UserDao
import com.rajdeep.flow.data.local.dao.VoiceSessionDao
import com.rajdeep.flow.data.local.database.Converters
import com.rajdeep.flow.data.local.entities.UserEntity
import com.rajdeep.flow.data.local.entities.ServerEntity
import com.rajdeep.flow.data.local.entities.ChannelEntity
import com.rajdeep.flow.data.local.entities.MessageEntity
import com.rajdeep.flow.data.local.entities.VoiceSessionEntity
import com.rajdeep.flow.data.local.entities.AttachmentEntity

@Database(
    entities = [
        UserEntity::class,
        ServerEntity::class,
        ChannelEntity::class,
        MessageEntity::class,
        VoiceSessionEntity::class,
        AttachmentEntity::class,
    ],
    version = 6, // Incremented version
    exportSchema = false // Or true if you want to export schema to a folder
)
@TypeConverters(Converters::class) // Assuming you have a Converters class
abstract class AppDatabase : RoomDatabase() {

    abstract fun channelDao(): ChannelDao
    abstract fun messageDao(): MessageDao
    abstract fun serverDao(): ServerDao
    abstract fun userDao(): UserDao
    abstract fun voiceSessionDao(): VoiceSessionDao
    abstract fun attachmentDao(): AttachmentDao // Added AttachmentDao

}
