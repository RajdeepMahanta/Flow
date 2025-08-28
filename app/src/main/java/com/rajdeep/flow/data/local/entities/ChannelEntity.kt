package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "channels",
    foreignKeys = [
        ForeignKey(
            entity = ServerEntity::class,
            parentColumns = ["serverId"],
            childColumns = ["serverId"],
            onDelete = ForeignKey.CASCADE // If a server is deleted, its channels are also deleted
        )
    ],
    indices = [Index(value = ["serverId"])] // Index for faster queries by serverId
)
data class ChannelEntity(
    @PrimaryKey
    val channelId: String,

    val serverId: String, // Foreign key to ServerEntity
    val name: String,
    val type: String, // e.g., "TEXT", "VOICE"
    val topic: String? // Optional channel topic
)
