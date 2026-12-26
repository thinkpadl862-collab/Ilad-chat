package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)
}

@Dao
interface ServerDao {
    @Query("SELECT * FROM servers ORDER BY createdAt ASC")
    fun observeAllServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE isJoined = 1 ORDER BY createdAt ASC")
    fun observeJoinedServers(): Flow<List<ServerEntity>>

    @Query("SELECT * FROM servers WHERE UPPER(inviteCode) = UPPER(:code) LIMIT 1")
    suspend fun findByInviteCode(code: String): ServerEntity?

    @Query("SELECT COUNT(*) FROM servers")
    suspend fun countServers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServer(server: ServerEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(servers: List<ServerEntity>)

    @Query("UPDATE servers SET isJoined = :joined WHERE id = :serverId")
    suspend fun setJoined(serverId: String, joined: Boolean)
}

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels ORDER BY type ASC, createdAt ASC")
    fun observeAllChannels(): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE serverId = :serverId ORDER BY type ASC, createdAt ASC")
    fun observeChannelsForServer(serverId: String): Flow<List<ChannelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChannel(channel: ChannelEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(channels: List<ChannelEntity>)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun observeMessagesForChannel(channelId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE isQueuedOffline = 1 ORDER BY timestamp ASC")
    fun observeQueuedMessages(): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages WHERE isQueuedOffline = 1")
    fun observeQueuedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM messages WHERE channelId = :channelId")
    suspend fun countInChannel(channelId: String): Int

    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(messages: List<MessageEntity>)

    @Query("UPDATE messages SET isQueuedOffline = 0 WHERE isQueuedOffline = 1")
    suspend fun flushOfflineQueue(): Int

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessage(id: String)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements WHERE isActive = 1 ORDER BY createdAt DESC LIMIT 1")
    fun observeActiveAnnouncement(): Flow<AnnouncementEntity?>

    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("UPDATE announcements SET isActive = 0")
    suspend fun deactivateAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity)
}

@Dao
interface ViolationDao {
    @Query("SELECT * FROM violation_reports ORDER BY timestamp DESC")
    fun observeAllReports(): Flow<List<ViolationReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ViolationReportEntity)

    @Update
    suspend fun updateReport(report: ViolationReportEntity)

    @Query("DELETE FROM violation_reports WHERE id = :id")
    suspend fun deleteReport(id: String)

    @Query("DELETE FROM violation_reports")
    suspend fun clearAll()
}

@Dao
interface ReelDao {
    @Query("SELECT * FROM reels ORDER BY createdAt DESC")
    fun observeAllReels(): Flow<List<ReelEntity>>

    @Query("SELECT COUNT(*) FROM reels")
    suspend fun countReels(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReel(reel: ReelEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(reels: List<ReelEntity>)

    @Update
    suspend fun updateReel(reel: ReelEntity)

    @Query("DELETE FROM reels WHERE id = :id")
    suspend fun deleteReel(id: String)
}

@Dao
interface ReelCommentDao {
    @Query("SELECT * FROM reel_comments ORDER BY timestamp ASC")
    fun observeAllComments(): Flow<List<ReelCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ReelCommentEntity)

    @Query("DELETE FROM reel_comments WHERE reelId = :reelId")
    suspend fun deleteForReel(reelId: String)
}

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories WHERE expiresAt > :now ORDER BY createdAt DESC")
    fun observeActiveStories(now: Long): Flow<List<StoryEntity>>

    @Query("SELECT COUNT(*) FROM stories")
    suspend fun countStories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStory(story: StoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(stories: List<StoryEntity>)

    @Query("UPDATE stories SET isViewed = 1 WHERE id = :storyId")
    suspend fun markViewed(storyId: String)

    @Query("DELETE FROM stories WHERE id = :id")
    suspend fun deleteStory(id: String)

    @Query("DELETE FROM stories WHERE expiresAt <= :now")
    suspend fun deleteExpired(now: Long)
}

@Dao
interface MusicTrackDao {
    @Query("SELECT * FROM music_tracks ORDER BY isPreset DESC, createdAt ASC")
    fun observeAllTracks(): Flow<List<MusicTrackEntity>>

    @Query("SELECT COUNT(*) FROM music_tracks")
    suspend fun countTracks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: MusicTrackEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(tracks: List<MusicTrackEntity>)

    @Query("DELETE FROM music_tracks WHERE id = :id")
    suspend fun deleteTrack(id: String)
}

@Dao
interface ContestDao {
    @Query("SELECT * FROM contests ORDER BY createdAt DESC")
    fun observeAllContests(): Flow<List<ContestEntity>>

    @Query("SELECT COUNT(*) FROM contests")
    suspend fun countContests(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContest(contest: ContestEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(contests: List<ContestEntity>)

    @Update
    suspend fun updateContest(contest: ContestEntity)

    @Query("DELETE FROM contests WHERE id = :id")
    suspend fun deleteContest(id: String)
}

@Dao
interface UserNoteDao {
    @Query("SELECT * FROM user_notes WHERE expiresAt > :now ORDER BY createdAt DESC")
    fun observeActiveNotes(now: Long): Flow<List<UserNoteEntity>>

    @Query("SELECT COUNT(*) FROM user_notes")
    suspend fun countNotes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: UserNoteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(notes: List<UserNoteEntity>)

    @Query("DELETE FROM user_notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM user_notes WHERE expiresAt <= :now")
    suspend fun deleteExpired(now: Long)
}

@Dao
interface DirectMessageDao {
    @Query("SELECT * FROM direct_messages ORDER BY timestamp ASC")
    fun observeAllDirectMessages(): Flow<List<DirectMessageEntity>>

    @Query("SELECT COUNT(*) FROM direct_messages")
    suspend fun countDirectMessages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: DirectMessageEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(msgs: List<DirectMessageEntity>)
}

@Dao
interface ProfilePostDao {
    @Query("SELECT * FROM profile_posts ORDER BY createdAt DESC")
    fun observeAllPosts(): Flow<List<ProfilePostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPost(post: ProfilePostEntity)

    @Update
    suspend fun updatePost(post: ProfilePostEntity)

    @Query("DELETE FROM profile_posts WHERE id = :id")
    suspend fun deletePost(id: String)
}

@Dao
interface AiChatMessageDao {
    @Query("SELECT * FROM ai_chat_messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<AiChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAll()
}

