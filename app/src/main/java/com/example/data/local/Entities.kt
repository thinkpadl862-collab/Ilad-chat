package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val passwordHash: String,
    val avatarColorHex: String = "#E5253A",
    val avatarUrl: String = "",
    val status: String = "ONLINE",
    val bio: String = "",
    val premiumPlan: String = "NONE",
    val premiumExpiresAt: Long = 0L,
    val customBadge: String = "PRO",
    val bannerPreset: String = "crimson_wave",
    val createdAt: Long = System.currentTimeMillis()
) {
    val hasActivePremium: Boolean
        get() = premiumPlan != "NONE" && (premiumExpiresAt == 0L || premiumExpiresAt > System.currentTimeMillis())
}

@Entity(tableName = "servers")
data class ServerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortCode: String,
    val accentColorHex: String = "#E5253A",
    val description: String = "",
    val inviteCode: String,
    val ownerId: String,
    val isJoined: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val serverId: String,
    val name: String,
    val type: String = "TEXT",
    val topic: String = "",
    val bitrateKbps: Int = 64,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val channelId: String,
    val serverId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatarColor: String,
    val senderAvatarUrl: String = "",
    val senderBadge: String = "",
    val content: String,
    val attachmentLabel: String = "",
    val attachmentSizeMb: Double = 0.0,
    val attachmentUri: String = "",
    val isQueuedOffline: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val text: String,
    val authorName: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "violation_reports")
data class ViolationReportEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val serverName: String,
    val channelName: String,
    val messageText: String,
    val matchedWord: String,
    val spokenSummaryAr: String,
    val audioFilePath: String = "",
    val webhookStatus: String = "PENDING_CONFIG",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey val id: String,
    val title: String,
    val creatorName: String,
    val category: String,
    val videoUrl: String = "",
    val sourceType: String = "SAMPLE",
    val accentColorHex: String = "#E5253A",
    val caption: String = "",
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reel_comments")
data class ReelCommentEntity(
    @PrimaryKey val id: String,
    val reelId: String,
    val authorName: String,
    val authorUsername: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val displayName: String,
    val avatarColorHex: String,
    val mediaType: String = "TEXT",
    val mediaUri: String = "",
    val textContent: String = "",
    val bgColorHex: String = "#E5253A",
    val musicTrackId: String = "",
    val musicTitle: String = "",
    val musicGenre: String = "",
    val musicCustomUri: String = "",
    val clipStartSec: Int = 0,
    val clipDurationSec: Int = 15,
    val isViewed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 86_400_000L
)

@Entity(tableName = "music_tracks")
data class MusicTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val audioUrl: String = "",
    val bpm: Int = 110,
    val isPreset: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
