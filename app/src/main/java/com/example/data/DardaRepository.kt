package com.example.data

import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.ChannelEntity
import com.example.data.local.ContestEntity
import com.example.data.local.DirectMessageEntity
import com.example.data.local.MessageEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ProfilePostEntity
import com.example.data.local.ReelCommentEntity
import com.example.data.local.ReelEntity
import com.example.data.local.ServerEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserNoteEntity
import com.example.data.local.ViolationReportEntity
import com.example.data.model.ChannelType
import com.example.data.model.DEV_ACCOUNT_ID
import com.example.data.model.PremiumPlan
import com.example.data.model.ReelCategories
import com.example.data.model.UserStatus
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.util.UUID

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val code: String) : AuthResult()
}

class DardaRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val serverDao = db.serverDao()
    private val channelDao = db.channelDao()
    private val messageDao = db.messageDao()
    private val announcementDao = db.announcementDao()
    private val violationDao = db.violationDao()
    private val reelDao = db.reelDao()
    private val reelCommentDao = db.reelCommentDao()
    private val storyDao = db.storyDao()
    private val musicTrackDao = db.musicTrackDao()
    private val contestDao = db.contestDao()
    private val userNoteDao = db.userNoteDao()
    private val directMessageDao = db.directMessageDao()
    private val profilePostDao = db.profilePostDao()
    private val aiChatMessageDao = db.aiChatMessageDao()

    val allUsers: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allServers: Flow<List<ServerEntity>> = serverDao.observeAllServers()
    val joinedServers: Flow<List<ServerEntity>> = serverDao.observeJoinedServers()
    val allChannels: Flow<List<ChannelEntity>> = channelDao.observeAllChannels()
    val allMessages: Flow<List<MessageEntity>> = messageDao.observeAllMessages()
    val queuedMessages: Flow<List<MessageEntity>> = messageDao.observeQueuedMessages()
    val queuedCount: Flow<Int> = messageDao.observeQueuedCount()
    val activeAnnouncement: Flow<AnnouncementEntity?> = announcementDao.observeActiveAnnouncement()
    val allViolationReports: Flow<List<ViolationReportEntity>> = violationDao.observeAllReports()
    val allReels: Flow<List<ReelEntity>> = reelDao.observeAllReels()
    val allReelComments: Flow<List<ReelCommentEntity>> = reelCommentDao.observeAllComments()
    val activeStories: Flow<List<StoryEntity>> = storyDao.observeActiveStories(System.currentTimeMillis())
    val allMusicTracks: Flow<List<MusicTrackEntity>> = musicTrackDao.observeAllTracks()
    val allContests: Flow<List<ContestEntity>> = contestDao.observeAllContests()
    val activeNotes: Flow<List<UserNoteEntity>> = userNoteDao.observeActiveNotes(System.currentTimeMillis())
    val allDirectMessages: Flow<List<DirectMessageEntity>> = directMessageDao.observeAllDirectMessages()
    val allProfilePosts: Flow<List<ProfilePostEntity>> = profilePostDao.observeAllPosts()
    val allAiChatMessages: Flow<List<AiChatMessageEntity>> = aiChatMessageDao.observeAllMessages()

    fun observeUser(id: String): Flow<UserEntity?> = userDao.observeUserById(id)

    fun observeMessagesForChannel(channelId: String): Flow<List<MessageEntity>> =
        messageDao.observeMessagesForChannel(channelId)

    fun hashPassword(raw: String): String {
        val salted = "darda_v1_salt::$raw"
        val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    suspend fun ensureSeeded() {
        if (userDao.countUsers() == 0) {
            val now = System.currentTimeMillis()
            val seedUsers = listOf(
                UserEntity(
                    id = "user_youssef",
                    username = "youssef_ma",
                    displayName = "Youssef",
                    passwordHash = hashPassword("1234"),
                    avatarColorHex = "#E5253A",
                    status = UserStatus.ONLINE.key,
                    bio = "Casablanca gamer • Valorant & Rocket League • Darija/EN",
                    premiumPlan = PremiumPlan.NONE.key,
                    premiumExpiresAt = 0L,
                    customBadge = "PRO",
                    bannerPreset = "crimson_wave",
                    createdAt = now - 86_400_000L * 10
                ),
                UserEntity(
                    id = "user_sara",
                    username = "sara_casa",
                    displayName = "Sara K.",
                    passwordHash = hashPassword("demo_sara"),
                    avatarColorHex = "#FFFFFF",
                    status = UserStatus.ONLINE.key,
                    bio = "UI designer & night squad leader",
                    premiumPlan = PremiumPlan.YEAR_1.key,
                    premiumExpiresAt = now + 86_400_000L * 320,
                    customBadge = "VIP",
                    bannerPreset = "zellige_pulse",
                    createdAt = now - 86_400_000L * 8
                ),
                UserEntity(
                    id = "user_amine",
                    username = "amine_rb",
                    displayName = "Amine",
                    passwordHash = hashPassword("demo_amine"),
                    avatarColorHex = "#10B981",
                    status = UserStatus.BUSY.key,
                    bio = "In ranked match — ping me on #valorant-lfg",
                    premiumPlan = PremiumPlan.MONTH_2.key,
                    premiumExpiresAt = now + 86_400_000L * 45,
                    customBadge = "OG",
                    bannerPreset = "studio_wave",
                    createdAt = now - 86_400_000L * 6
                ),
                UserEntity(
                    id = "user_omar",
                    username = "omar_atlas",
                    displayName = "Omar",
                    passwordHash = hashPassword("demo_omar"),
                    avatarColorHex = "#F59E0B",
                    status = UserStatus.INVISIBLE.key,
                    bio = "Android dev & sound engineer",
                    premiumPlan = PremiumPlan.NONE.key,
                    premiumExpiresAt = 0L,
                    customBadge = "ATLAS",
                    bannerPreset = "none",
                    createdAt = now - 86_400_000L * 4
                )
            )
            userDao.insertAllIgnore(seedUsers)
        }

        // Always ensure the official pinned developer account exists
        val nowForDev = System.currentTimeMillis()
        userDao.insertAllIgnore(
            listOf(
                UserEntity(
                    id = DEV_ACCOUNT_ID,
                    username = "imad_dev",
                    displayName = "عماد - المطور (Imad)",
                    passwordHash = hashPassword("1946"),
                    avatarColorHex = "#E5253A",
                    status = UserStatus.ONLINE.key,
                    bio = "Official Imad Chat Developer • Report users or chat directly anytime.",
                    premiumPlan = PremiumPlan.YEAR_1.key,
                    premiumExpiresAt = nowForDev + 86_400_000L * 3650,
                    customBadge = "DEV",
                    bannerPreset = "crimson_wave",
                    followersCountDisplay = "20M",
                    isVerified = true,
                    createdAt = nowForDev - 86_400_000L * 30
                )
            )
        )

        if (serverDao.countServers() == 0) {
            val now = System.currentTimeMillis()
            val servers = listOf(
                ServerEntity(
                    id = "srv_casa",
                    name = "Casa Gamers",
                    shortCode = "CG",
                    accentColorHex = "#E5253A",
                    description = "Moroccan gaming hub • Low-RAM squads & night vocal lobbies",
                    inviteCode = "CASA-26",
                    ownerId = "user_sara",
                    isJoined = true,
                    createdAt = now - 86_400_000L * 9
                ),
                ServerEntity(
                    id = "srv_dev",
                    name = "Darija Dev",
                    shortCode = "DD",
                    accentColorHex = "#3B82F6",
                    description = "Code, Kotlin, Web & hardware chat in Darija",
                    inviteCode = "DEV-MA",
                    ownerId = "user_amine",
                    isJoined = true,
                    createdAt = now - 86_400_000L * 7
                ),
                ServerEntity(
                    id = "srv_atlas",
                    name = "Atlas Café",
                    shortCode = "AC",
                    accentColorHex = "#10B981",
                    description = "Chill voice rooms, music vibes & late night talks",
                    inviteCode = "ATLAS-9",
                    ownerId = "user_omar",
                    isJoined = false,
                    createdAt = now - 86_400_000L * 5
                )
            )
            serverDao.insertAllIgnore(servers)

            val channels = listOf(
                ChannelEntity("ch_casa_gen", "srv_casa", "general", ChannelType.TEXT.key, "Marhba bikoum • Welcome to Casa Gamers!", 64, now - 800_000L),
                ChannelEntity("ch_casa_lfg", "srv_casa", "valorant-lfg", ChannelType.TEXT.key, "Find teammates for ranked matches", 64, now - 700_000L),
                ChannelEntity("ch_casa_media", "srv_casa", "clips-media", ChannelType.TEXT.key, "Share game highlights & setups", 64, now - 600_000L),
                ChannelEntity("vc_casa_main", "srv_casa", "Main Lobby", ChannelType.VOICE.key, "Daily chill & squad voice room", 64, now - 500_000L),
                ChannelEntity("vc_casa_rank", "srv_casa", "Rank Push HD", ChannelType.VOICE.key, "Low-latency tactical comms", 192, now - 400_000L),

                ChannelEntity("ch_dev_darija", "srv_dev", "chat-darija", ChannelType.TEXT.key, "Tech talk & projects in Moroccan Darija", 64, now - 300_000L),
                ChannelEntity("ch_dev_android", "srv_dev", "android-kotlin", ChannelType.TEXT.key, "Compose, Gradle & performance tips", 64, now - 250_000L),
                ChannelEntity("vc_dev_chill", "srv_dev", "Code & Chill", ChannelType.VOICE.key, "Coworking voice studio", 192, now - 200_000L),

                ChannelEntity("ch_atlas_salaam", "srv_atlas", "salaam", ChannelType.TEXT.key, "Say hi & meet the community", 64, now - 150_000L),
                ChannelEntity("vc_atlas_sawt", "srv_atlas", "Sawt Night", ChannelType.VOICE.key, "Evening acoustic & hangout room", 192, now - 100_000L)
            )
            channelDao.insertAllIgnore(channels)

            val messages = listOf(
                MessageEntity(
                    id = "msg_1",
                    channelId = "ch_casa_gen",
                    serverId = "srv_casa",
                    senderId = "user_sara",
                    senderName = "Sara K.",
                    senderAvatarColor = "#FFFFFF",
                    senderBadge = "VIP",
                    content = "Marhba bikoum f Imad Chat! Turn on Low-RAM Mode in Settings if you're gaming on a light device.",
                    timestamp = now - 3_600_000L * 4
                ),
                MessageEntity(
                    id = "msg_2",
                    channelId = "ch_casa_gen",
                    serverId = "srv_casa",
                    senderId = "user_amine",
                    senderName = "Amine",
                    senderAvatarColor = "#10B981",
                    senderBadge = "OG",
                    content = "سلام الخوت! شكون واجد لشي ماتش فـ Main Lobby هاد الليلة؟",
                    timestamp = now - 3_600_000L * 2
                ),
                MessageEntity(
                    id = "msg_3",
                    channelId = "ch_casa_gen",
                    serverId = "srv_casa",
                    senderId = "user_youssef",
                    senderName = "Youssef",
                    senderAvatarColor = "#E5253A",
                    senderBadge = "",
                    content = "Safi ana jay daba — give me 5 minutes!",
                    timestamp = now - 3_600_000L
                ),
                MessageEntity(
                    id = "msg_4",
                    channelId = "ch_casa_lfg",
                    serverId = "srv_casa",
                    senderId = "user_amine",
                    senderName = "Amine",
                    senderAvatarColor = "#10B981",
                    senderBadge = "OG",
                    content = "LF2 Gold/Plat • EU Paris server • Mic required in Rank Push HD.",
                    timestamp = now - 1_800_000L
                ),
                MessageEntity(
                    id = "msg_5",
                    channelId = "ch_dev_darija",
                    serverId = "srv_dev",
                    senderId = "user_omar",
                    senderName = "Omar",
                    senderAvatarColor = "#F59E0B",
                    senderBadge = "",
                    content = "تقدر تبدل بين العربية (RTL) والإنجليزية من الإعدادات فـ أي وقت!",
                    timestamp = now - 2_400_000L
                )
            )
            messageDao.insertAllIgnore(messages)
        }

        // Purge any expired stories (> 24h old)
        val nowMs = System.currentTimeMillis()
        storyDao.deleteExpired(nowMs)

        // Always ensure required Moroccan artist presets exist
        val artistPresets = listOf(
            MusicTrackEntity("trk_lmorphine", "Lmorphine", "Lmorphine · Moroccan Rap", "Moroccan Rap", "", 138, true, nowMs - 900_000L),
            MusicTrackEntity("trk_lferda", "Lferda", "Lferda · Moroccan Trap", "Trap", "", 142, true, nowMs - 800_000L),
            MusicTrackEntity("trk_stormy", "Stormy", "Stormy · Moroccan Rap", "Moroccan Rap", "", 134, true, nowMs - 700_000L),
            MusicTrackEntity("trk_show", "Show", "Show · Street Vibes", "Trap", "", 128, true, nowMs - 600_000L),
            MusicTrackEntity("trk_inkonnu", "Inkonnu", "Inkonnu · Melodic Rap", "Moroccan Rap", "", 116, true, nowMs - 500_000L)
        )
        musicTrackDao.insertAllIgnore(artistPresets)

        if (musicTrackDao.countTracks() <= artistPresets.size) {
            val presetTracks = listOf(
                MusicTrackEntity(
                    id = "trk_chaabi",
                    title = "Lila Chaabi 6/8",
                    artist = "Casa Folklore Loop",
                    genre = "Chaabi",
                    audioUrl = "",
                    bpm = 126,
                    isPreset = true,
                    createdAt = nowMs - 400_000L
                ),
                MusicTrackEntity(
                    id = "trk_rai",
                    title = "Sunset Rai Pulse",
                    artist = "Oujda Synth Vibes",
                    genre = "Rai",
                    audioUrl = "",
                    bpm = 104,
                    isPreset = true,
                    createdAt = nowMs - 300_000L
                ),
                MusicTrackEntity(
                    id = "trk_rap",
                    title = "Casa Night 808",
                    artist = "Moroccan Trap Beat",
                    genre = "Moroccan Rap",
                    audioUrl = "",
                    bpm = 132,
                    isPreset = true,
                    createdAt = nowMs - 200_000L
                ),
                MusicTrackEntity(
                    id = "trk_gnawa",
                    title = "Guembri Atlas Groove",
                    artist = "Essaouira Trance Loop",
                    genre = "Gnawa",
                    audioUrl = "",
                    bpm = 96,
                    isPreset = true,
                    createdAt = nowMs - 100_000L
                )
            )
            musicTrackDao.insertAllIgnore(presetTracks)
        }

        if (reelDao.countReels() == 0) {
            val seedReels = listOf(
                ReelEntity(
                    id = "reel_bilal_1",
                    title = "Freestyle Casablanca Nights",
                    creatorName = "Bilal Frayha",
                    category = ReelCategories.BILAL_FRAYHA,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#E5253A",
                    caption = "Replace or add real YouTube Shorts, Instagram Reels, or MP4 links anytime from + or Developer Panel.",
                    likesCount = 1284,
                    isLikedByMe = false,
                    createdAt = nowMs - 600_000L
                ),
                ReelEntity(
                    id = "reel_bilal_2",
                    title = "Studio Session — Hook Preview",
                    creatorName = "Bilal Frayha",
                    category = ReelCategories.BILAL_FRAYHA,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#B3192B",
                    caption = "Raw studio take recorded in Casa • Drop your feedback in the comments!",
                    likesCount = 942,
                    isLikedByMe = false,
                    createdAt = nowMs - 500_000L
                ),
                ReelEntity(
                    id = "reel_raw_1",
                    title = "Late Night Gaming Setup Tour",
                    creatorName = "Raw Souelt",
                    category = ReelCategories.RAW_SOUELT,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#2563EB",
                    caption = "Low-RAM optimized build for smooth squad voice comms & ranked games.",
                    likesCount = 756,
                    isLikedByMe = false,
                    createdAt = nowMs - 400_000L
                ),
                ReelEntity(
                    id = "reel_raw_2",
                    title = "Quick Edit Breakdown 9:16",
                    creatorName = "Raw Souelt",
                    category = ReelCategories.RAW_SOUELT,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#10B981",
                    caption = "Fast pacing, crisp sound design, and clean transitions.",
                    likesCount = 531,
                    isLikedByMe = false,
                    createdAt = nowMs - 300_000L
                ),
                ReelEntity(
                    id = "reel_meme_1",
                    title = "ملي كيكون البنغ 999 فـ آخر راوند",
                    creatorName = "ميمز مغربية",
                    category = ReelCategories.MOROCCAN_MEMES,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#D97706",
                    caption = "هادشي كيوقع ديما فـ السكواد 😂 طاغي صاحبك اللي كيموت الأول!",
                    likesCount = 2410,
                    isLikedByMe = false,
                    createdAt = nowMs - 200_000L
                ),
                ReelEntity(
                    id = "reel_meme_2",
                    title = "مول الحانوت والريزو ديال 3G",
                    creatorName = "ميمز مغربية",
                    category = ReelCategories.MOROCCAN_MEMES,
                    videoUrl = "",
                    sourceType = "SAMPLE",
                    accentColorHex = "#8B5CF6",
                    caption = "كلاسيك مغربية — شاركها فـ #general دابا!",
                    likesCount = 1875,
                    isLikedByMe = false,
                    createdAt = nowMs - 100_000L
                )
            )
            reelDao.insertAllIgnore(seedReels)
            reelCommentDao.insertComment(
                ReelCommentEntity(
                    id = "rc_seed_1",
                    reelId = "reel_bilal_1",
                    authorName = "Sara K.",
                    authorUsername = "sara_casa",
                    content = "Fire vibe! 🔥",
                    timestamp = nowMs - 180_000L
                )
            )
            reelCommentDao.insertComment(
                ReelCommentEntity(
                    id = "rc_seed_2",
                    reelId = "reel_meme_1",
                    authorName = "Amine",
                    authorUsername = "amine_rb",
                    content = "واقعي بزاف 😂😂😂",
                    timestamp = nowMs - 120_000L
                )
            )
        }

        if (storyDao.countStories() == 0) {
            val seedStories = listOf(
                StoryEntity(
                    id = "st_sara",
                    userId = "user_sara",
                    username = "sara_casa",
                    displayName = "Sara K.",
                    avatarColorHex = "#FFFFFF",
                    mediaType = "TEXT",
                    textContent = "سهرة اليوم فـ Main Lobby مع اللعب 🎮🔥",
                    bgColorHex = "#E5253A",
                    musicTrackId = "trk_chaabi",
                    musicTitle = "Lila Chaabi 6/8",
                    musicGenre = "Chaabi",
                    clipStartSec = 0,
                    clipDurationSec = 15,
                    isViewed = false,
                    createdAt = nowMs - 3_600_000L * 2,
                    expiresAt = nowMs + 3_600_000L * 22
                ),
                StoryEntity(
                    id = "st_amine",
                    userId = "user_amine",
                    username = "amine_rb",
                    displayName = "Amine",
                    avatarColorHex = "#10B981",
                    mediaType = "TEXT",
                    textContent = "Rank push night — Imad Chat HD Vocal ON 🎧",
                    bgColorHex = "#141418",
                    musicTrackId = "trk_rap",
                    musicTitle = "Casa Night 808",
                    musicGenre = "Moroccan Rap",
                    clipStartSec = 5,
                    clipDurationSec = 15,
                    isViewed = false,
                    createdAt = nowMs - 3_600_000L * 3,
                    expiresAt = nowMs + 3_600_000L * 21
                ),
                StoryEntity(
                    id = "st_omar",
                    userId = "user_omar",
                    username = "omar_atlas",
                    displayName = "Omar",
                    avatarColorHex = "#F59E0B",
                    mediaType = "TEXT",
                    textContent = "أجواء الصويرة والغروب 🇲🇦",
                    bgColorHex = "#B3192B",
                    musicTrackId = "trk_gnawa",
                    musicTitle = "Guembri Atlas Groove",
                    musicGenre = "Gnawa",
                    clipStartSec = 2,
                    clipDurationSec = 15,
                    isViewed = false,
                    createdAt = nowMs - 3_600_000L * 4,
                    expiresAt = nowMs + 3_600_000L * 20
                )
            )
            storyDao.insertAllIgnore(seedStories)
        }
    }

    suspend fun login(username: String, password: String): AuthResult {
        val cleanUser = username.trim().removePrefix("@")
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("empty_fields")
        }
        val existing = userDao.findByUsername(cleanUser) ?: return AuthResult.Error("user_not_found")
        if (existing.passwordHash != hashPassword(password)) {
            return AuthResult.Error("wrong_password")
        }
        return AuthResult.Success(existing)
    }

    suspend fun signUp(displayName: String, username: String, password: String, avatarColorHex: String): AuthResult {
        val cleanName = displayName.trim()
        val cleanUser = username.trim().removePrefix("@").lowercase().replace(" ", "_")
        if (cleanName.isEmpty() || cleanUser.length < 3 || password.length < 4) {
            return AuthResult.Error("invalid_signup")
        }
        if (userDao.findByUsername(cleanUser) != null) {
            return AuthResult.Error("username_taken")
        }
        val newUser = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            username = cleanUser,
            displayName = cleanName,
            passwordHash = hashPassword(password),
            avatarColorHex = avatarColorHex,
            status = UserStatus.ONLINE.key,
            bio = "",
            premiumPlan = PremiumPlan.NONE.key,
            createdAt = System.currentTimeMillis()
        )
        userDao.upsertUser(newUser)
        return AuthResult.Success(newUser)
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        username: String,
        avatarColorHex: String,
        avatarUrl: String,
        status: UserStatus,
        bio: String,
        customBadge: String,
        bannerPreset: String
    ): AuthResult {
        val existing = userDao.findById(userId) ?: return AuthResult.Error("user_not_found")
        val cleanUser = username.trim().removePrefix("@").lowercase().replace(" ", "_")
        val conflict = userDao.findByUsername(cleanUser)
        if (conflict != null && conflict.id != userId) {
            return AuthResult.Error("username_taken")
        }
        val updated = existing.copy(
            displayName = displayName.trim().ifEmpty { existing.displayName },
            username = cleanUser.ifEmpty { existing.username },
            avatarColorHex = avatarColorHex,
            avatarUrl = avatarUrl.trim(),
            status = status.key,
            bio = bio.trim(),
            customBadge = if (existing.hasActivePremium) customBadge else existing.customBadge,
            bannerPreset = if (existing.hasActivePremium) bannerPreset else existing.bannerPreset
        )
        userDao.updateUser(updated)
        return AuthResult.Success(updated)
    }

    suspend fun setUserPremiumPlan(userId: String, plan: PremiumPlan): UserEntity? {
        val existing = userDao.findById(userId) ?: return null
        val expiresAt = if (plan == PremiumPlan.NONE) {
            0L
        } else {
            System.currentTimeMillis() + plan.durationDays * 86_400_000L
        }
        val updated = existing.copy(
            premiumPlan = plan.key,
            premiumExpiresAt = expiresAt
        )
        userDao.updateUser(updated)
        return updated
    }

    suspend fun createServer(name: String, accentColorHex: String, description: String, ownerId: String): ServerEntity {
        val cleanName = name.trim()
        val shortCode = cleanName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { cleanName.take(2).uppercase() }
        val serverId = "srv_${UUID.randomUUID().toString().take(8)}"
        val inviteCode = "${shortCode.take(2).uppercase()}-${(1000..9999).random()}"
        val server = ServerEntity(
            id = serverId,
            name = cleanName,
            shortCode = shortCode.take(3),
            accentColorHex = accentColorHex,
            description = description.trim(),
            inviteCode = inviteCode,
            ownerId = ownerId,
            isJoined = true,
            createdAt = System.currentTimeMillis()
        )
        serverDao.upsertServer(server)
        // Add default text & voice channels
        channelDao.upsertChannel(
            ChannelEntity(
                id = "ch_${UUID.randomUUID().toString().take(8)}",
                serverId = serverId,
                name = "general",
                type = ChannelType.TEXT.key,
                topic = "Welcome to $cleanName"
            )
        )
        channelDao.upsertChannel(
            ChannelEntity(
                id = "vc_${UUID.randomUUID().toString().take(8)}",
                serverId = serverId,
                name = "Voice Lounge",
                type = ChannelType.VOICE.key,
                topic = "Main vocal room",
                bitrateKbps = 64
            )
        )
        return server
    }

    suspend fun joinServerById(serverId: String) {
        serverDao.setJoined(serverId, true)
    }

    suspend fun joinServerByInvite(code: String): ServerEntity? {
        val server = serverDao.findByInviteCode(code.trim()) ?: return null
        serverDao.setJoined(server.id, true)
        return server
    }

    suspend fun createChannel(
        serverId: String,
        name: String,
        type: ChannelType,
        topic: String,
        bitrateKbps: Int
    ): ChannelEntity {
        val cleanName = if (type == ChannelType.TEXT) {
            name.trim().lowercase().replace(" ", "-").ifEmpty { "new-channel" }
        } else {
            name.trim().ifEmpty { "New Vocal" }
        }
        val channel = ChannelEntity(
            id = "${if (type == ChannelType.TEXT) "ch" else "vc"}_${UUID.randomUUID().toString().take(8)}",
            serverId = serverId,
            name = cleanName,
            type = type.key,
            topic = topic.trim(),
            bitrateKbps = bitrateKbps,
            createdAt = System.currentTimeMillis()
        )
        channelDao.upsertChannel(channel)
        return channel
    }

    suspend fun sendMessage(
        channelId: String,
        serverId: String,
        sender: UserEntity,
        content: String,
        attachmentLabel: String = "",
        attachmentSizeMb: Double = 0.0,
        attachmentUri: String = "",
        queuedOffline: Boolean = false
    ) {
        val msg = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            channelId = channelId,
            serverId = serverId,
            senderId = sender.id,
            senderName = sender.displayName,
            senderAvatarColor = sender.avatarColorHex,
            senderAvatarUrl = sender.avatarUrl,
            senderBadge = if (sender.hasActivePremium) sender.customBadge else "",
            content = content.trim(),
            attachmentLabel = attachmentLabel,
            attachmentSizeMb = attachmentSizeMb,
            attachmentUri = attachmentUri,
            isQueuedOffline = queuedOffline,
            timestamp = System.currentTimeMillis()
        )
        messageDao.insertMessage(msg)
    }

    suspend fun flushOfflineQueue(): Int = messageDao.flushOfflineQueue()

    suspend fun deleteMessage(messageId: String) = messageDao.deleteMessage(messageId)

    suspend fun publishAnnouncement(text: String, authorName: String) {
        announcementDao.deactivateAll()
        if (text.isNotBlank()) {
            announcementDao.insertAnnouncement(
                AnnouncementEntity(
                    id = "ann_${UUID.randomUUID().toString().take(8)}",
                    text = text.trim(),
                    authorName = authorName,
                    isActive = true,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearAnnouncement() {
        announcementDao.deactivateAll()
    }

    suspend fun logViolationReport(report: ViolationReportEntity) {
        violationDao.insertReport(report)
    }

    suspend fun updateViolationReport(report: ViolationReportEntity) {
        violationDao.updateReport(report)
    }

    suspend fun deleteViolationReport(reportId: String) {
        violationDao.deleteReport(reportId)
    }

    suspend fun clearAllViolations() {
        violationDao.clearAll()
    }

    // Reels
    fun detectReelSourceType(url: String): String {
        val clean = url.trim().lowercase()
        return when {
            clean.isEmpty() -> "SAMPLE"
            clean.contains("youtube.com") || clean.contains("youtu.be") -> "YOUTUBE"
            clean.contains("instagram.com") -> "INSTAGRAM"
            clean.startsWith("content://") || clean.startsWith("file://") -> "LOCAL"
            clean.endsWith(".mp4") || clean.endsWith(".webm") || clean.endsWith(".m3u8") -> "MP4"
            else -> "MP4"
        }
    }

    suspend fun upsertReel(reel: ReelEntity) {
        reelDao.upsertReel(reel)
    }

    suspend fun toggleReelLike(reel: ReelEntity) {
        val nextLiked = !reel.isLikedByMe
        val nextCount = (reel.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        reelDao.upsertReel(reel.copy(isLikedByMe = nextLiked, likesCount = nextCount))
    }

    suspend fun deleteReel(reelId: String) {
        reelDao.deleteReel(reelId)
        reelCommentDao.deleteForReel(reelId)
    }

    suspend fun addReelComment(reelId: String, authorName: String, authorUsername: String, content: String) {
        reelCommentDao.insertComment(
            ReelCommentEntity(
                id = "rc_${UUID.randomUUID().toString().take(8)}",
                reelId = reelId,
                authorName = authorName,
                authorUsername = authorUsername,
                content = content.trim(),
                timestamp = System.currentTimeMillis()
            )
        )
    }

    // Stories (24h auto-expiration)
    suspend fun purgeExpiredStories() {
        storyDao.deleteExpired(System.currentTimeMillis())
    }

    suspend fun createStory(story: StoryEntity) {
        storyDao.upsertStory(story)
    }

    suspend fun markStoryViewed(storyId: String) {
        storyDao.markViewed(storyId)
    }

    suspend fun deleteStory(storyId: String) {
        storyDao.deleteStory(storyId)
    }

    // Music Tracks
    suspend fun upsertMusicTrack(track: MusicTrackEntity) {
        musicTrackDao.upsertTrack(track)
    }

    suspend fun deleteMusicTrack(trackId: String) {
        musicTrackDao.deleteTrack(trackId)
    }

    // Ensure new Contests, Notes & Welcome DM are seeded
    suspend fun ensureExtendedSeeds() {
        val nowMs = System.currentTimeMillis()
        userNoteDao.deleteExpired(nowMs)

        if (contestDao.countContests() == 0) {
            contestDao.insertAllIgnore(
                listOf(
                    ContestEntity(
                        id = "cnt_valorant_ma",
                        title = "بطولة السكوادات — Imad Chat Cup",
                        prize = "1,500 درهم + VIP سنة كاملة",
                        rules = "كوّن سكواد من 3 لاعبين، ادخل لسيرفر Casa Gamers، وسجّل قبل انتهاء الموعد.",
                        deadline = "31 Dec 2026",
                        participantsCount = 48,
                        isJoinedByMe = false,
                        createdAt = nowMs - 300_000L
                    ),
                    ContestEntity(
                        id = "cnt_ai_reel",
                        title = "مسابقة أحسن AI Reel مغربي",
                        prize = "500 درهم + شارة PRO",
                        rules = "ولّد Reel بالذكاء الاصطناعي من قسم الريلز أو انشر فكرة مضحكة بالدارجة.",
                        deadline = "15 Jan 2027",
                        participantsCount = 112,
                        isJoinedByMe = false,
                        createdAt = nowMs - 150_000L
                    )
                )
            )
        }

        if (userNoteDao.countNotes() == 0) {
            userNoteDao.insertAllIgnore(
                listOf(
                    UserNoteEntity(
                        id = "note_imad",
                        userId = DEV_ACCOUNT_ID,
                        username = "imad_dev",
                        displayName = "عماد - المطور",
                        avatarColorHex = "#E5253A",
                        text = "مرحباً بكم فـ Imad Chat!",
                        emoji = "👑",
                        musicTrackId = "trk_stormy",
                        musicTitle = "Stormy",
                        musicGenre = "Moroccan Rap",
                        createdAt = nowMs - 1_200_000L,
                        expiresAt = nowMs + 86_400_000L
                    ),
                    UserNoteEntity(
                        id = "note_sara",
                        userId = "user_sara",
                        username = "sara_casa",
                        displayName = "Sara K.",
                        avatarColorHex = "#FFFFFF",
                        text = "كنسمع Lmorphine دابا",
                        emoji = "🔥",
                        musicTrackId = "trk_lmorphine",
                        musicTitle = "Lmorphine",
                        musicGenre = "Moroccan Rap",
                        createdAt = nowMs - 900_000L,
                        expiresAt = nowMs + 86_400_000L
                    ),
                    UserNoteEntity(
                        id = "note_amine",
                        userId = "user_amine",
                        username = "amine_rb",
                        displayName = "Amine",
                        avatarColorHex = "#10B981",
                        text = "شكون واجد للمسابقة؟",
                        emoji = "🎮",
                        musicTrackId = "trk_inkonnu",
                        musicTitle = "Inkonnu",
                        musicGenre = "Moroccan Rap",
                        createdAt = nowMs - 600_000L,
                        expiresAt = nowMs + 86_400_000L
                    )
                )
            )
        }

        if (directMessageDao.countDirectMessages() == 0) {
            directMessageDao.insertAllIgnore(
                listOf(
                    DirectMessageEntity(
                        id = "dm_welcome_imad",
                        peerId = DEV_ACCOUNT_ID,
                        senderId = DEV_ACCOUNT_ID,
                        senderName = "عماد - المطور (Imad)",
                        content = "سلام! أنا عماد المطور ديال Imad Chat. إيلا بغيتي تبلغ على شي واحد ولا عندك اقتراح، كتب ليا هنا مباشرة.",
                        timestamp = nowMs - 1_800_000L
                    ),
                    DirectMessageEntity(
                        id = "dm_sara_1",
                        peerId = "user_sara",
                        senderId = "user_sara",
                        senderName = "Sara K.",
                        content = "واش شفتي الريلز الجديدة؟ 1,050+ فيديو كيتقراو مباشرة!",
                        timestamp = nowMs - 600_000L
                    )
                )
            )
        }
    }

    // Contests CRUD
    suspend fun upsertContest(contest: ContestEntity) = contestDao.upsertContest(contest)

    suspend fun toggleJoinContest(contest: ContestEntity) {
        val nextJoined = !contest.isJoinedByMe
        val nextCount = (contest.participantsCount + if (nextJoined) 1 else -1).coerceAtLeast(0)
        contestDao.updateContest(contest.copy(isJoinedByMe = nextJoined, participantsCount = nextCount))
    }

    suspend fun deleteContest(contestId: String) = contestDao.deleteContest(contestId)

    // Notes CRUD (24h auto-expiration)
    suspend fun purgeExpiredNotes() = userNoteDao.deleteExpired(System.currentTimeMillis())

    suspend fun upsertNote(note: UserNoteEntity) = userNoteDao.upsertNote(note)

    suspend fun deleteNote(noteId: String) = userNoteDao.deleteNote(noteId)

    // Direct Messages
    suspend fun sendDirectMessage(msg: DirectMessageEntity) = directMessageDao.insertMessage(msg)

    // Profile Posts
    suspend fun upsertProfilePost(post: ProfilePostEntity) = profilePostDao.upsertPost(post)

    suspend fun togglePostLike(post: ProfilePostEntity) {
        val nextLiked = !post.isLikedByMe
        val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        profilePostDao.updatePost(post.copy(isLikedByMe = nextLiked, likesCount = nextCount))
    }

    suspend fun deleteProfilePost(postId: String) = profilePostDao.deletePost(postId)

    // 20M Followers Unlock Code
    suspend fun unlock20MFollowers(userId: String) {
        val user = userDao.findById(userId) ?: return
        userDao.updateUser(user.copy(followersCountDisplay = "20M", isVerified = true))
    }

    // AI Assistant Chat History
    suspend fun insertAiMessage(msg: AiChatMessageEntity) = aiChatMessageDao.insertMessage(msg)

    suspend fun clearAiMessages() = aiChatMessageDao.clearAll()
}

