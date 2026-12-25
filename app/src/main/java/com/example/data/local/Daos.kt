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
