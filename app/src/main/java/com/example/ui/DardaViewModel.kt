package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MoroccanBeatPlayer
import com.example.audio.NetworkMonitor
import com.example.audio.VoiceAudioManager
import com.example.data.AuthResult
import com.example.data.DardaRepository
import com.example.data.local.AnnouncementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ReelCommentEntity
import com.example.data.local.ReelEntity
import com.example.data.local.ServerEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserPrefs
import com.example.data.local.ViolationReportEntity
import com.example.data.model.AppScreen
import com.example.data.model.AudioOutputDevice
import com.example.data.model.ChannelType
import com.example.data.model.MainTab
import com.example.data.model.PremiumPlan
import com.example.data.model.StoryBgPalette
import com.example.data.model.UserStatus
import com.example.data.model.VoiceRoomParticipant
import com.example.moderation.ProfanityFilter
import com.example.moderation.VoiceAlertManager
import com.example.moderation.WebhookDispatchResult
import com.example.moderation.WhatsAppWebhookClient
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class VoiceRoomState(
    val connectedChannelId: String? = null,
    val isMuted: Boolean = false,
    val isDeafened: Boolean = false,
    val isHdAudio: Boolean = false,
    val isScreenSharing1080p: Boolean = false,
    val hasMicPermission: Boolean = false,
    val availableDevices: List<AudioOutputDevice> = emptyList(),
    val selectedDevice: AudioOutputDevice? = null
)

data class PendingAttachment(
    val label: String,
    val sizeMb: Double,
    val uriString: String
)

data class MainUiState(
    val isInitialized: Boolean = false,
    val prefs: UserPrefs = UserPrefs(),
    val currentUser: UserEntity? = null,
    val currentScreen: AppScreen = AppScreen.AUTH,
    val backStack: List<AppScreen> = emptyList(),
    val allUsers: List<UserEntity> = emptyList(),
    val allServers: List<ServerEntity> = emptyList(),
    val joinedServers: List<ServerEntity> = emptyList(),
    val allChannels: List<ChannelEntity> = emptyList(),
    val allMessages: List<MessageEntity> = emptyList(),
    val selectedServerId: String? = null,
    val selectedChannelId: String? = null,
    val queuedCount: Int = 0,
    val isSystemOnline: Boolean = true,
    val activeAnnouncement: AnnouncementEntity? = null,
    val dismissedAnnouncementId: String? = null,
    val voiceState: VoiceRoomState = VoiceRoomState(),
    val micLevel: Float = 0f,
    val isSelfSpeaking: Boolean = false,
    val pendingAttachment: PendingAttachment? = null,
    val isDeveloperUnlocked: Boolean = false,
    val authErrorCode: String? = null,
    val violationReports: List<ViolationReportEntity> = emptyList(),
    val activeMainTab: MainTab = MainTab.CHAT,
    val reels: List<ReelEntity> = emptyList(),
    val reelComments: List<ReelCommentEntity> = emptyList(),
    val stories: List<StoryEntity> = emptyList(),
    val musicTracks: List<MusicTrackEntity> = emptyList()
) {
    val blockedWords: List<String>
        get() = ProfanityFilter.parseWordList(prefs.blockedWordsCsv)
    val isEffectivelyOnline: Boolean
        get() = isSystemOnline && !prefs.simulatedOffline

    val selectedServer: ServerEntity?
        get() = joinedServers.firstOrNull { it.id == selectedServerId }
            ?: joinedServers.firstOrNull()

    val serverChannels: List<ChannelEntity>
        get() = selectedServer?.let { srv ->
            allChannels.filter { it.serverId == srv.id }
        } ?: emptyList()

    val selectedChannel: ChannelEntity?
        get() = serverChannels.firstOrNull { it.id == selectedChannelId }
            ?: serverChannels.firstOrNull()

    val channelMessages: List<MessageEntity>
        get() = selectedChannel?.let { ch ->
            allMessages.filter { it.channelId == ch.id }
        } ?: emptyList()

    val visibleAnnouncement: AnnouncementEntity?
        get() = activeAnnouncement?.takeIf { it.id != dismissedAnnouncementId }

    val voiceParticipants: List<VoiceRoomParticipant>
        get() {
            val ch = selectedChannel ?: return emptyList()
            if (ch.type != ChannelType.VOICE.key) return emptyList()
            val list = mutableListOf<VoiceRoomParticipant>()
            if (voiceState.connectedChannelId == ch.id && currentUser != null) {
                list.add(
                    VoiceRoomParticipant(
                        id = currentUser.id,
                        displayName = currentUser.displayName,
                        username = currentUser.username,
                        avatarColorHex = currentUser.avatarColorHex,
                        isSelf = true,
                        isSpeaking = isSelfSpeaking && !voiceState.isMuted && !voiceState.isDeafened,
                        isMuted = voiceState.isMuted || voiceState.isDeafened,
                        isDeafened = voiceState.isDeafened,
                        badge = if (currentUser.hasActivePremium) currentUser.customBadge else ""
                    )
                )
            }
            // Show other seeded community users present in popular rooms for lively preview
            val sampleUsers = allUsers.filter { it.id != currentUser?.id }
            sampleUsers.take(if (ch.name.contains("Lobby", true) || ch.name.contains("Rank", true)) 2 else 1)
                .forEachIndexed { idx, u ->
                    list.add(
                        VoiceRoomParticipant(
                            id = u.id,
                            displayName = u.displayName,
                            username = u.username,
                            avatarColorHex = u.avatarColorHex,
                            isSelf = false,
                            isSpeaking = idx == 0 && voiceState.connectedChannelId == ch.id && !prefs.lowRamMode,
                            isMuted = idx == 1,
                            isDeafened = false,
                            badge = if (u.hasActivePremium) u.customBadge else ""
                        )
                    )
                }
            return list
        }
}

sealed class UiEvent {
    data class Toast(val messageKey: String, val count: Int = 0) : UiEvent()
    data class ErrorToast(val messageKey: String) : UiEvent()
}

class DardaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = DardaRepository(db)
    private val preferences = AppPreferences(application)
    private val networkMonitor = NetworkMonitor(application)
    private val voiceAudioManager = VoiceAudioManager(application)
    private val voiceAlertManager = VoiceAlertManager(application)
    private val moroccanBeatPlayer = MoroccanBeatPlayer(application)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _navState = MutableStateFlow(NavSnapshot())
    private val _voiceState = MutableStateFlow(
        VoiceRoomState(
            availableDevices = voiceAudioManager.getAvailableOutputDevices(),
            selectedDevice = voiceAudioManager.getAvailableOutputDevices().firstOrNull()
        )
    )
    private val _pendingAttachment = MutableStateFlow<PendingAttachment?>(null)
    private val _authErrorCode = MutableStateFlow<String?>(null)
    private val _dismissedAnnouncementId = MutableStateFlow<String?>(null)
    private val _isDeveloperUnlocked = MutableStateFlow(false)
    private val _isInitialized = MutableStateFlow(false)
    private val _isSystemOnline = MutableStateFlow(true)

    private var micJob: Job? = null
    private var previousEffectivelyOnline = true

    private data class NavSnapshot(
        val screen: AppScreen = AppScreen.AUTH,
        val backStack: List<AppScreen> = emptyList(),
        val selectedServerId: String? = null,
        val selectedChannelId: String? = null,
        val activeMainTab: MainTab = MainTab.CHAT
    )

    private data class MediaBundle(
        val reels: List<ReelEntity> = emptyList(),
        val reelComments: List<ReelCommentEntity> = emptyList(),
        val stories: List<StoryEntity> = emptyList(),
        val musicTracks: List<MusicTrackEntity> = emptyList()
    )

    private val mediaBundleFlow = combine(
        repository.allReels,
        repository.allReelComments,
        repository.activeStories,
        repository.allMusicTracks
    ) { reels, comments, stories, tracks ->
        MediaBundle(reels, comments, stories, tracks)
    }

    private val dataBundleFlow = combine(
        combine(
            repository.allUsers,
            repository.allServers,
            repository.allChannels,
            repository.allMessages,
            repository.activeAnnouncement
        ) { users, servers, channels, messages, announcement ->
            DataBundle(users, servers, channels, messages, announcement, emptyList(), MediaBundle())
        },
        repository.allViolationReports,
        mediaBundleFlow
    ) { bundle, reports, media ->
        bundle.copy(violationReports = reports, media = media)
    }

    private val localBundleFlow = combine(
        _navState,
        _voiceState,
        _pendingAttachment,
        _authErrorCode,
        _dismissedAnnouncementId
    ) { nav, voice, att, err, dismissed ->
        LocalBundle(nav, voice, att, err, dismissed)
    }

    private val statusBundleFlow = combine(
        _isInitialized,
        _isSystemOnline,
        _isDeveloperUnlocked,
        voiceAudioManager.micLevel,
        voiceAudioManager.isSpeaking
    ) { init, online, dev, level, speaking ->
        StatusBundle(init, online, dev, level, speaking)
    }

    val uiState: StateFlow<MainUiState> = combine(
        preferences.prefsFlow,
        repository.queuedCount,
        dataBundleFlow,
        localBundleFlow,
        statusBundleFlow
    ) { prefs, queuedCount, data, local, status ->
        val currentUser = data.users.firstOrNull { it.id == prefs.currentUserId }
        val joinedServers = data.servers.filter { it.isJoined }
        val resolvedServerId = local.nav.selectedServerId
            ?.takeIf { id -> joinedServers.any { it.id == id } }
            ?: joinedServers.firstOrNull()?.id
        val serverChannels = data.channels.filter { it.serverId == resolvedServerId }
        val resolvedChannelId = local.nav.selectedChannelId
            ?.takeIf { id -> serverChannels.any { it.id == id } }
            ?: serverChannels.firstOrNull()?.id

        val screen = when {
            !status.initialized -> AppScreen.AUTH
            currentUser == null -> AppScreen.AUTH
            local.nav.screen == AppScreen.AUTH -> AppScreen.MAIN
            else -> local.nav.screen
        }

        MainUiState(
            isInitialized = status.initialized,
            prefs = prefs,
            currentUser = currentUser,
            currentScreen = screen,
            backStack = local.nav.backStack,
            allUsers = data.users,
            allServers = data.servers,
            joinedServers = joinedServers,
            allChannels = data.channels,
            allMessages = data.messages,
            selectedServerId = resolvedServerId,
            selectedChannelId = resolvedChannelId,
            queuedCount = queuedCount,
            isSystemOnline = status.systemOnline,
            activeAnnouncement = data.announcement,
            dismissedAnnouncementId = local.dismissedAnnouncementId,
            voiceState = local.voice,
            micLevel = status.micLevel,
            isSelfSpeaking = status.isSpeaking,
            pendingAttachment = local.attachment,
            isDeveloperUnlocked = status.devUnlocked,
            authErrorCode = local.authError,
            violationReports = data.violationReports,
            activeMainTab = local.nav.activeMainTab,
            reels = data.media.reels,
            reelComments = data.media.reelComments,
            stories = data.media.stories,
            musicTracks = data.media.musicTracks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private data class DataBundle(
        val users: List<UserEntity>,
        val servers: List<ServerEntity>,
        val channels: List<ChannelEntity>,
        val messages: List<MessageEntity>,
        val announcement: AnnouncementEntity?,
        val violationReports: List<ViolationReportEntity>,
        val media: MediaBundle
    )

    private data class LocalBundle(
        val nav: NavSnapshot,
        val voice: VoiceRoomState,
        val attachment: PendingAttachment?,
        val authError: String?,
        val dismissedAnnouncementId: String?
    )

    private data class StatusBundle(
        val initialized: Boolean,
        val systemOnline: Boolean,
        val devUnlocked: Boolean,
        val micLevel: Float,
        val isSpeaking: Boolean
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.purgeExpiredStories()
            _isInitialized.value = true
        }
        viewModelScope.launch {
            networkMonitor.isSystemOnline.collect { online ->
                _isSystemOnline.value = online
                checkAutoFlush()
            }
        }
        viewModelScope.launch {
            preferences.prefsFlow.collect {
                checkAutoFlush()
            }
        }
    }

    private suspend fun checkAutoFlush() {
        val state = uiState.value
        val nowOnline = state.isEffectivelyOnline
        if (nowOnline && !previousEffectivelyOnline) {
            val flushed = repository.flushOfflineQueue()
            if (flushed > 0) {
                _events.tryEmit(UiEvent.Toast("flushed", flushed))
            }
        }
        previousEffectivelyOnline = nowOnline
    }

    // Navigation
    fun navigateTo(screen: AppScreen) {
        val current = _navState.value
        if (current.screen == screen) return
        _navState.value = current.copy(
            screen = screen,
            backStack = current.backStack + current.screen
        )
    }

    fun navigateBack() {
        val current = _navState.value
        val prev = current.backStack.lastOrNull() ?: AppScreen.MAIN
        _navState.value = current.copy(
            screen = prev,
            backStack = if (current.backStack.isNotEmpty()) current.backStack.dropLast(1) else emptyList()
        )
    }

    fun selectServer(serverId: String) {
        val channels = uiState.value.allChannels.filter { it.serverId == serverId }
        _navState.value = _navState.value.copy(
            selectedServerId = serverId,
            selectedChannelId = channels.firstOrNull()?.id,
            screen = AppScreen.MAIN,
            backStack = emptyList()
        )
    }

    fun selectChannel(channelId: String) {
        _navState.value = _navState.value.copy(
            selectedChannelId = channelId,
            activeMainTab = MainTab.CHAT,
            screen = AppScreen.MAIN
        )
    }

    fun selectMainTab(tab: MainTab) {
        if (tab != MainTab.CHAT) {
            moroccanBeatPlayer.stop()
        }
        _navState.value = _navState.value.copy(activeMainTab = tab)
    }

    // Auth
    fun clearAuthError() {
        _authErrorCode.value = null
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            when (val res = repository.login(username, password)) {
                is AuthResult.Success -> {
                    _authErrorCode.value = null
                    preferences.setCurrentUserId(res.user.id)
                    _navState.value = _navState.value.copy(screen = AppScreen.MAIN, backStack = emptyList())
                }
                is AuthResult.Error -> _authErrorCode.value = res.code
            }
        }
    }

    fun signUp(displayName: String, username: String, password: String, colorHex: String) {
        viewModelScope.launch {
            when (val res = repository.signUp(displayName, username, password, colorHex)) {
                is AuthResult.Success -> {
                    _authErrorCode.value = null
                    preferences.setCurrentUserId(res.user.id)
                    _navState.value = _navState.value.copy(screen = AppScreen.MAIN, backStack = emptyList())
                }
                is AuthResult.Error -> _authErrorCode.value = res.code
            }
        }
    }

    fun demoLogin() {
        login("youssef_ma", "1234")
    }

    fun logout() {
        disconnectVoice()
        viewModelScope.launch {
            preferences.setCurrentUserId("")
            _isDeveloperUnlocked.value = false
            _navState.value = NavSnapshot(screen = AppScreen.AUTH)
        }
    }

    // Profile
    fun saveProfile(
        displayName: String,
        username: String,
        avatarColorHex: String,
        avatarUrl: String,
        status: UserStatus,
        bio: String,
        customBadge: String,
        bannerPreset: String
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            when (repository.updateProfile(
                userId = user.id,
                displayName = displayName,
                username = username,
                avatarColorHex = avatarColorHex,
                avatarUrl = avatarUrl,
                status = status,
                bio = bio,
                customBadge = customBadge,
                bannerPreset = bannerPreset
            )) {
                is AuthResult.Success -> {
                    _events.tryEmit(UiEvent.Toast("profile_saved"))
                    navigateBack()
                }
                is AuthResult.Error -> {
                    _events.tryEmit(UiEvent.ErrorToast("username_taken"))
                }
            }
        }
    }

    // Preferences
    fun toggleArabicRtl(enabled: Boolean) {
        viewModelScope.launch { preferences.setArabicRtl(enabled) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setDarkMode(enabled) }
    }

    fun toggleLowRamMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setLowRamMode(enabled) }
    }

    fun toggleSimulatedOffline(offline: Boolean) {
        viewModelScope.launch {
            preferences.setSimulatedOffline(offline)
            if (!offline) {
                val flushed = repository.flushOfflineQueue()
                if (flushed > 0) {
                    _events.tryEmit(UiEvent.Toast("flushed", flushed))
                }
            }
        }
    }

    fun reconnectAndFlushQueue() {
        viewModelScope.launch {
            preferences.setSimulatedOffline(false)
            val flushed = repository.flushOfflineQueue()
            if (flushed > 0) {
                _events.tryEmit(UiEvent.Toast("flushed", flushed))
            }
        }
    }

    // Servers & Channels
    fun createServer(name: String, accentColorHex: String, description: String) {
        val owner = uiState.value.currentUser ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            val srv = repository.createServer(name, accentColorHex, description, owner.id)
            selectServer(srv.id)
            _events.tryEmit(UiEvent.Toast("server_created"))
        }
    }

    fun joinServer(serverId: String) {
        viewModelScope.launch {
            repository.joinServerById(serverId)
            selectServer(serverId)
            _events.tryEmit(UiEvent.Toast("server_joined"))
        }
    }

    fun joinServerByCode(code: String) {
        if (code.isBlank()) return
        viewModelScope.launch {
            val srv = repository.joinServerByInvite(code)
            if (srv != null) {
                selectServer(srv.id)
                _events.tryEmit(UiEvent.Toast("server_joined"))
            } else {
                _events.tryEmit(UiEvent.ErrorToast("invalid_invite"))
            }
        }
    }

    fun createChannel(name: String, type: ChannelType, topic: String, isHd: Boolean) {
        val server = uiState.value.selectedServer ?: return
        if (name.isBlank()) return
        val bitrate = if (type == ChannelType.VOICE && isHd && uiState.value.currentUser?.hasActivePremium == true) 192 else 64
        viewModelScope.launch {
            val ch = repository.createChannel(server.id, name, type, topic, bitrate)
            _navState.value = _navState.value.copy(selectedChannelId = ch.id)
        }
    }

    // Messaging & Attachments
    fun attachPickedMedia(uri: Uri) {
        val context = getApplication<Application>()
        var fileName = "media_${System.currentTimeMillis() % 10000}.jpg"
        var sizeBytes = 1_400_000L
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.let { if (it.isNotBlank()) fileName = it }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        } catch (_: Exception) {
        }
        val sizeMb = (sizeBytes / (1024.0 * 1024.0)).coerceAtLeast(0.1)
        val maxMb = if (uiState.value.currentUser?.hasActivePremium == true) 100.0 else 8.0
        if (sizeMb > maxMb) {
            _events.tryEmit(UiEvent.ErrorToast("file_too_large"))
            return
        }
        _pendingAttachment.value = PendingAttachment(
            label = fileName,
            sizeMb = sizeMb,
            uriString = uri.toString()
        )
    }

    fun clearPendingAttachment() {
        _pendingAttachment.value = null
    }

    fun sendMessage(content: String) {
        val state = uiState.value
        val user = state.currentUser ?: return
        val channel = state.selectedChannel ?: return
        val server = state.selectedServer ?: return
        val attachment = _pendingAttachment.value
        if (content.isBlank() && attachment == null) return

        val isOffline = !state.isEffectivelyOnline
        if (isOffline && !user.hasActivePremium) {
            _events.tryEmit(UiEvent.ErrorToast("offline_free_locked"))
            return
        }

        // Profanity Moderation Check (normalizes Darija/Arabizi leetspeak & Arabic variants)
        if (content.isNotBlank()) {
            val moderation = ProfanityFilter.check(content, state.blockedWords)
            if (moderation.isBlocked) {
                viewModelScope.launch {
                    val reportId = "vio_${UUID.randomUUID().toString().take(8)}"
                    val summaryAr = voiceAlertManager.buildArabicAlertSummary(
                        username = user.username,
                        serverName = server.name,
                        channelName = channel.name
                    )
                    val initialReport = ViolationReportEntity(
                        id = reportId,
                        username = user.username,
                        displayName = user.displayName,
                        serverName = server.name,
                        channelName = channel.name,
                        messageText = content.trim(),
                        matchedWord = moderation.matchedWord ?: "",
                        spokenSummaryAr = summaryAr,
                        webhookStatus = "PENDING_CONFIG",
                        timestamp = System.currentTimeMillis()
                    )
                    repository.logViolationReport(initialReport)

                    // Generate spoken Arabic alert audio file + speak alert
                    val audioFile = voiceAlertManager.synthesizeToWav(reportId, summaryAr)
                    val dispatchResult = WhatsAppWebhookClient.dispatchVoiceReport(
                        report = initialReport,
                        destinationPhone = state.prefs.whatsappAlertNumber,
                        audioFile = audioFile
                    )
                    val newStatus = when (dispatchResult) {
                        is WebhookDispatchResult.Sent -> "SENT"
                        is WebhookDispatchResult.Failed -> "FAILED"
                        is WebhookDispatchResult.PlaceholderReady -> "PENDING_CONFIG"
                    }
                    repository.updateViolationReport(
                        initialReport.copy(
                            audioFilePath = audioFile?.absolutePath ?: "",
                            webhookStatus = newStatus
                        )
                    )
                    if (!state.prefs.lowRamMode) {
                        voiceAlertManager.speak(summaryAr)
                    }
                }
                _events.tryEmit(UiEvent.ErrorToast("message_blocked"))
                return
            }
        }

        viewModelScope.launch {
            repository.sendMessage(
                channelId = channel.id,
                serverId = server.id,
                sender = user,
                content = content,
                attachmentLabel = attachment?.label ?: "",
                attachmentSizeMb = attachment?.sizeMb ?: 0.0,
                attachmentUri = attachment?.uriString ?: "",
                queuedOffline = isOffline
            )
            _pendingAttachment.value = null
            if (isOffline) {
                _events.tryEmit(UiEvent.Toast("queued"))
            }
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch { repository.deleteMessage(messageId) }
    }

    // Voice Room
    fun onMicPermissionResult(granted: Boolean) {
        _voiceState.value = _voiceState.value.copy(hasMicPermission = granted)
        restartMicMonitoringIfNeeded()
    }

    fun joinVoiceChannel(channelId: String) {
        val devices = voiceAudioManager.getAvailableOutputDevices()
        val selected = _voiceState.value.selectedDevice
            ?.takeIf { prev -> devices.any { it.id == prev.id } }
            ?: devices.firstOrNull()
        _voiceState.value = _voiceState.value.copy(
            connectedChannelId = channelId,
            availableDevices = devices,
            selectedDevice = selected,
            isMuted = false,
            isDeafened = false
        )
        restartMicMonitoringIfNeeded()
    }

    fun disconnectVoice() {
        micJob?.cancel()
        micJob = null
        voiceAudioManager.stopMonitoring()
        _voiceState.value = _voiceState.value.copy(
            connectedChannelId = null,
            isScreenSharing1080p = false
        )
    }

    fun toggleMute() {
        val curr = _voiceState.value
        val nextMuted = !curr.isMuted
        _voiceState.value = curr.copy(
            isMuted = nextMuted,
            isDeafened = if (!nextMuted) false else curr.isDeafened
        )
        restartMicMonitoringIfNeeded()
    }

    fun toggleDeafen() {
        val curr = _voiceState.value
        val nextDeafened = !curr.isDeafened
        _voiceState.value = curr.copy(
            isDeafened = nextDeafened,
            isMuted = if (nextDeafened) true else false
        )
        restartMicMonitoringIfNeeded()
    }

    fun refreshAudioDevices() {
        val devices = voiceAudioManager.getAvailableOutputDevices()
        _voiceState.value = _voiceState.value.copy(
            availableDevices = devices,
            selectedDevice = _voiceState.value.selectedDevice
                ?.takeIf { prev -> devices.any { it.id == prev.id } }
                ?: devices.firstOrNull()
        )
    }

    fun selectAudioDevice(device: AudioOutputDevice) {
        voiceAudioManager.applyOutputDevice(device)
        _voiceState.value = _voiceState.value.copy(selectedDevice = device)
    }

    fun toggleHdAudio() {
        val user = uiState.value.currentUser ?: return
        if (!user.hasActivePremium) {
            navigateTo(AppScreen.PREMIUM)
            return
        }
        _voiceState.value = _voiceState.value.copy(isHdAudio = !_voiceState.value.isHdAudio)
    }

    fun toggleScreenShare1080p() {
        val user = uiState.value.currentUser ?: return
        if (!user.hasActivePremium) {
            navigateTo(AppScreen.PREMIUM)
            return
        }
        _voiceState.value = _voiceState.value.copy(isScreenSharing1080p = !_voiceState.value.isScreenSharing1080p)
    }

    private fun restartMicMonitoringIfNeeded() {
        micJob?.cancel()
        val v = _voiceState.value
        val shouldCapture = v.connectedChannelId != null && v.hasMicPermission && !v.isMuted && !v.isDeafened
        if (shouldCapture) {
            micJob = viewModelScope.launch {
                voiceAudioManager.monitorMicrophone(true)
            }
        } else {
            voiceAudioManager.stopMonitoring()
        }
    }

    // Premium
    fun activateOwnPremiumPlan(plan: PremiumPlan) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.setUserPremiumPlan(user.id, plan)
            _events.tryEmit(UiEvent.Toast("premium_activated"))
        }
    }

    // Developer Panel (PIN: 1946)
    fun tryUnlockDeveloper(pin: String): Boolean {
        return if (pin.trim() == "1946") {
            _isDeveloperUnlocked.value = true
            navigateTo(AppScreen.DEVELOPER)
            true
        } else {
            false
        }
    }

    fun setPlanForUser(userId: String, plan: PremiumPlan) {
        viewModelScope.launch {
            repository.setUserPremiumPlan(userId, plan)
            _events.tryEmit(UiEvent.Toast("plan_updated"))
        }
    }

    fun publishGlobalAnnouncement(text: String) {
        val author = uiState.value.currentUser?.displayName ?: "Developer"
        viewModelScope.launch {
            _dismissedAnnouncementId.value = null
            repository.publishAnnouncement(text, author)
        }
    }

    fun clearGlobalAnnouncement() {
        viewModelScope.launch {
            repository.clearAnnouncement()
        }
    }

    fun dismissAnnouncementLocally(id: String) {
        _dismissedAnnouncementId.value = id
    }

    // Moderation & Voice Alerts (Developer Panel)
    fun playVoiceAlert(report: ViolationReportEntity) {
        voiceAlertManager.speak(report.spokenSummaryAr)
        _events.tryEmit(UiEvent.Toast("playing_voice_alert"))
    }

    fun addBlockedWord(rawWord: String) {
        val clean = rawWord.trim()
        if (clean.isEmpty()) return
        val current = uiState.value.blockedWords
        if (current.any { it.equals(clean, ignoreCase = true) }) return
        val updatedCsv = ProfanityFilter.serializeWordList(current + clean)
        viewModelScope.launch {
            preferences.setBlockedWordsCsv(updatedCsv)
            _events.tryEmit(UiEvent.Toast("word_added"))
        }
    }

    fun removeBlockedWord(word: String) {
        val updated = uiState.value.blockedWords.filterNot { it.equals(word, ignoreCase = true) }
        viewModelScope.launch {
            preferences.setBlockedWordsCsv(ProfanityFilter.serializeWordList(updated))
        }
    }

    fun resetBlockedWords() {
        viewModelScope.launch {
            preferences.setBlockedWordsCsv(ProfanityFilter.serializeWordList(ProfanityFilter.defaultBlockedWords))
            _events.tryEmit(UiEvent.Toast("words_reset"))
        }
    }

    fun saveWhatsAppAlertNumber(phone: String) {
        val cleaned = phone.trim().ifEmpty { WhatsAppWebhookClient.DEFAULT_ALERT_PHONE }
        viewModelScope.launch {
            preferences.setWhatsAppAlertNumber(cleaned)
            _events.tryEmit(UiEvent.Toast("whatsapp_saved"))
        }
    }

    fun deleteViolationReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteViolationReport(reportId)
        }
    }

    fun clearAllViolationReports() {
        viewModelScope.launch {
            repository.clearAllViolations()
        }
    }

    // Reels
    fun toggleReelLike(reel: ReelEntity) {
        viewModelScope.launch {
            repository.toggleReelLike(reel)
        }
    }

    fun addReelComment(reelId: String, content: String) {
        val user = uiState.value.currentUser ?: return
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addReelComment(
                reelId = reelId,
                authorName = user.displayName,
                authorUsername = user.username,
                content = content
            )
        }
    }

    fun shareReelToRoom(reel: ReelEntity, server: ServerEntity, channel: ChannelEntity) {
        val user = uiState.value.currentUser ?: return
        val linkPart = if (reel.videoUrl.isNotBlank()) "\n${reel.videoUrl}" else ""
        val formatted = "🎬 Reel · ${reel.creatorName} (${reel.category})\n${reel.title}$linkPart"
        viewModelScope.launch {
            repository.sendMessage(
                channelId = channel.id,
                serverId = server.id,
                sender = user,
                content = formatted,
                queuedOffline = !uiState.value.isEffectivelyOnline
            )
            _events.tryEmit(UiEvent.Toast("reel_shared"))
        }
    }

    fun upsertReel(
        id: String?,
        title: String,
        creatorName: String,
        category: String,
        videoUrl: String,
        caption: String
    ) {
        val existing = id?.let { targetId -> uiState.value.reels.firstOrNull { it.id == targetId } }
        val sourceType = repository.detectReelSourceType(videoUrl)
        val accent = when (category) {
            "Bilal Frayha" -> "#E5253A"
            "Raw Souelt" -> "#2563EB"
            else -> "#D97706"
        }
        val entity = ReelEntity(
            id = existing?.id ?: "reel_${UUID.randomUUID().toString().take(8)}",
            title = title.trim().ifEmpty { "$category Clip" },
            creatorName = creatorName.trim().ifEmpty { category },
            category = category,
            videoUrl = videoUrl.trim(),
            sourceType = sourceType,
            accentColorHex = existing?.accentColorHex ?: accent,
            caption = caption.trim(),
            likesCount = existing?.likesCount ?: 0,
            isLikedByMe = existing?.isLikedByMe ?: false,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertReel(entity)
        }
    }

    fun deleteReel(reelId: String) {
        viewModelScope.launch {
            repository.deleteReel(reelId)
        }
    }

    // Stories with Moroccan Music (24h auto-expiration)
    fun createStory(
        mediaType: String,
        mediaUri: String,
        textContent: String,
        bgHex: String,
        track: MusicTrackEntity?,
        customAudioUri: String,
        clipStartSec: Int
    ) {
        val user = uiState.value.currentUser ?: return
        val now = System.currentTimeMillis()
        val cleanCustom = customAudioUri.trim()
        val story = StoryEntity(
            id = "st_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            username = user.username,
            displayName = user.displayName,
            avatarColorHex = user.avatarColorHex,
            mediaType = mediaType,
            mediaUri = mediaUri.trim(),
            textContent = textContent.trim(),
            bgColorHex = bgHex.ifBlank { StoryBgPalette.first() },
            musicTrackId = track?.id ?: "",
            musicTitle = when {
                cleanCustom.isNotBlank() -> "Custom Audio"
                track != null -> track.title
                else -> ""
            },
            musicGenre = when {
                cleanCustom.isNotBlank() -> "Custom"
                track != null -> track.genre
                else -> ""
            },
            musicCustomUri = cleanCustom.ifBlank { track?.audioUrl ?: "" },
            clipStartSec = clipStartSec.coerceIn(0, 45),
            clipDurationSec = 15,
            isViewed = false,
            createdAt = now,
            expiresAt = now + 24L * 60L * 60L * 1000L
        )
        viewModelScope.launch {
            repository.purgeExpiredStories()
            repository.createStory(story)
            _events.tryEmit(UiEvent.Toast("story_posted"))
        }
    }

    fun markStoryViewed(storyId: String) {
        viewModelScope.launch {
            repository.markStoryViewed(storyId)
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteStory(storyId)
        }
    }

    fun playStoryAudio(story: StoryEntity) {
        val track = uiState.value.musicTracks.firstOrNull { it.id == story.musicTrackId }
        val resolvedUri = story.musicCustomUri.ifBlank { track?.audioUrl ?: "" }
        moroccanBeatPlayer.play(
            trackKey = "story_${story.id}",
            genre = story.musicGenre,
            audioUri = resolvedUri,
            bpm = track?.bpm ?: 112,
            startSec = story.clipStartSec
        )
    }

    fun previewMusicTrack(track: MusicTrackEntity, customUri: String = "", startSec: Int = 0) {
        moroccanBeatPlayer.setMuted(false)
        moroccanBeatPlayer.play(
            trackKey = "preview_${track.id}_${customUri.hashCode()}",
            genre = track.genre,
            audioUri = customUri.ifBlank { track.audioUrl },
            bpm = track.bpm,
            startSec = startSec
        )
    }

    fun setStoryAudioMuted(muted: Boolean) {
        moroccanBeatPlayer.setMuted(muted)
    }

    fun stopStoryAudio() {
        moroccanBeatPlayer.stop()
    }

    fun sendQuickStoryReply(story: StoryEntity, emoji: String) {
        val state = uiState.value
        val targetChannel = state.serverChannels.firstOrNull { it.type == ChannelType.TEXT.key }
            ?: state.allChannels.firstOrNull { it.type == ChannelType.TEXT.key }
            ?: return
        val targetServer = state.allServers.firstOrNull { it.id == targetChannel.serverId } ?: return
        val user = state.currentUser ?: return
        viewModelScope.launch {
            repository.sendMessage(
                channelId = targetChannel.id,
                serverId = targetServer.id,
                sender = user,
                content = "↩️ Story (@${story.username}): $emoji",
                queuedOffline = !state.isEffectivelyOnline
            )
            _events.tryEmit(UiEvent.Toast("story_reply_sent"))
        }
    }

    // Music Tracks (Developer Panel)
    fun upsertMusicTrack(
        id: String?,
        title: String,
        artist: String,
        genre: String,
        audioUrl: String,
        bpm: Int
    ) {
        val existing = id?.let { targetId -> uiState.value.musicTracks.firstOrNull { it.id == targetId } }
        val track = MusicTrackEntity(
            id = existing?.id ?: "trk_${UUID.randomUUID().toString().take(8)}",
            title = title.trim().ifEmpty { "$genre Beat" },
            artist = artist.trim().ifEmpty { "Moroccan Vibes" },
            genre = genre,
            audioUrl = audioUrl.trim(),
            bpm = bpm.coerceIn(70, 155),
            isPreset = existing?.isPreset ?: false,
            createdAt = existing?.createdAt ?: System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.upsertMusicTrack(track)
        }
    }

    fun deleteMusicTrack(trackId: String) {
        viewModelScope.launch {
            repository.deleteMusicTrack(trackId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        micJob?.cancel()
        voiceAudioManager.stopMonitoring()
        voiceAlertManager.shutdown()
        moroccanBeatPlayer.stop()
    }
}
