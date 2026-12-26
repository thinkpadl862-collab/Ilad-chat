package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ServerEntity::class,
        ChannelEntity::class,
        MessageEntity::class,
        AnnouncementEntity::class,
        ViolationReportEntity::class,
        ReelEntity::class,
        ReelCommentEntity::class,
        StoryEntity::class,
        MusicTrackEntity::class,
        ContestEntity::class,
        UserNoteEntity::class,
        DirectMessageEntity::class,
        ProfilePostEntity::class,
        AiChatMessageEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serverDao(): ServerDao
    abstract fun channelDao(): ChannelDao
    abstract fun messageDao(): MessageDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun violationDao(): ViolationDao
    abstract fun reelDao(): ReelDao
    abstract fun reelCommentDao(): ReelCommentDao
    abstract fun storyDao(): StoryDao
    abstract fun musicTrackDao(): MusicTrackDao
    abstract fun contestDao(): ContestDao
    abstract fun userNoteDao(): UserNoteDao
    abstract fun directMessageDao(): DirectMessageDao
    abstract fun profilePostDao(): ProfilePostDao
    abstract fun aiChatMessageDao(): AiChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "darda_local.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
