package com.rajdeep.flow.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
// Assuming Converters class is in this package or imported
// import com.rajdeep.flow.data.local.database.Converters 

@Entity(
    tableName = "voice_sessions",
    foreignKeys = [
        ForeignKey(
            entity = ChannelEntity::class,
            parentColumns = ["channelId"],
            childColumns = ["channelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["channelId"])]
)
data class VoiceSessionEntity(
    @PrimaryKey
    val sessionId: String,

    val channelId: String,

    val participantUserIds: List<String> = emptyList(), // Assuming this was uncommented as per previous steps

    val startTime: Long,
    val endTime: Long? = null,
    val isActive: Boolean = true
)
