package com.rajdeep.flow.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rajdeep.flow.data.local.dao.ChannelDao
import com.rajdeep.flow.data.local.dao.MessageDao
import com.rajdeep.flow.data.local.dao.ServerDao
import com.rajdeep.flow.data.local.dao.UserDao
import com.rajdeep.flow.data.local.entities.ChannelEntity
import com.rajdeep.flow.data.local.entities.MessageEntity
import com.rajdeep.flow.data.local.entities.ServerEntity
import com.rajdeep.flow.data.local.entities.UserEntity

/**
 * The main Room database for the application.
 *
 * This abstract class serves as the main access point to the persisted data.
 *
 * @Database annotation:
 * - `entities`: Lists all the data classes that represent tables in the database.
 * Each entity you create must be added to this array.
 * - `version`: The version of the database schema. If you change the schema (e.g., add a new
 * column or table), you MUST increment this version number.
 * - `exportSchema`: When set to `false`, Room doesn't export the database schema into a
 * folder. For production apps, it's recommended to set this to `true` to keep schema
 * history for migrations. We'll keep it `false` for simplicity for now.
 *
 * @TypeConverters annotation:
 * - Registers the `Converters` class, which tells Room how to handle data types that it
 * doesn't natively support (like Lists or Dates).
 */
@Database(
    entities = [
        UserEntity::class,
        ServerEntity::class,
        ChannelEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FlowDatabase : RoomDatabase() {

    // Abstract functions for each of the DAOs (Data Access Objects).
    // Room will automatically generate the implementation for these methods.
    // These functions provide access to the operations for each table.

    abstract fun userDao(): UserDao
    abstract fun serverDao(): ServerDao
    abstract fun channelDao(): ChannelDao
    abstract fun messageDao(): MessageDao

}
