package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelEntity
import com.example.data.local.ContestEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ReelEntity
import com.example.data.local.ServerEntity
import com.example.data.local.StoryEntity
import com.example.data.model.AppScreen
import com.example.data.model.AudioOutputDevice
import com.example.data.model.ChannelType
import com.example.data.model.MainTab
import com.example.ui.MainUiState
import com.example.ui.components.AnnouncementBannerBar
import com.example.ui.components.PremiumBadgePill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
    state: MainUiState,
    onSelectServer: (String) -> Unit,
    onSelectChannel: (String) -> Unit,
    onCreateServer: (String, String, String) -> Unit,
    onJoinServer: (String) -> Unit,
    onJoinByCode: (String) -> Unit,
    onCreateChannel: (String, ChannelType, String, Boolean) -> Unit,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onPickAttachment: (Uri) -> Unit,
    onClearAttachment: () -> Unit,
    onToggleOfflineSim: (Boolean) -> Unit,
    onReconnectAndFlush: () -> Unit,
    onMicPermissionResult: (Boolean) -> Unit,
    onJoinVoice: (String) -> Unit,
    onDisconnectVoice: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onRefreshDevices: () -> Unit,
    onSelectDevice: (AudioOutputDevice) -> Unit,
    onToggleHdAudio: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onDismissAnnouncement: (String) -> Unit,
    onSelectMainTab: (MainTab) -> Unit,
    onToggleReelLike: (ReelEntity) -> Unit,
    onAddReelComment: (String, String) -> Unit,
    onShareReelToRoom: (ReelEntity, ServerEntity, ChannelEntity) -> Unit,
    onAddReel: (String, String, String, String, String) -> Unit,
    onOpenAiReelGenerator: () -> Unit,
    onDismissAiReelGenerator: () -> Unit,
    onGenerateAiReel: (String, String, Int) -> Unit,
    onNarrateReelScene: (String) -> Unit,
    onStopReelNarration: () -> Unit,
    onCreateStory: (
        mediaType: String,
        mediaUri: String,
        textContent: String,
        bgHex: String,
        gradientEndHex: String,
        fontStyle: String,
        textColorHex: String,
        stickersCsv: String,
        track: MusicTrackEntity?,
        customAudioUri: String,
        clipStartSec: Int
    ) -> Unit,
    onMarkStoryViewed: (String) -> Unit,
    onPlayStoryAudio: (StoryEntity) -> Unit,
    onPreviewMusicTrack: (MusicTrackEntity, String, Int) -> Unit,
    onToggleStoryAudioMute: (Boolean) -> Unit,
    onStopStoryAudio: () -> Unit,
    onQuickStoryReply: (StoryEntity, String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onPostNote: (String, String, MusicTrackEntity?) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSendDirectMessage: (String, String) -> Unit,
    onToggleJoinContest: (ContestEntity) -> Unit,
    onSendAiPrompt: (String) -> Unit,
    onClearAiChat: () -> Unit
) {
    val strings = LocalAppStrings.current
    val currentUser = state.currentUser ?: return
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var showCreateStoryDialog by remember { mutableStateOf(false) }
    var activeStoryViewerIndex by remember { mutableStateOf<Int?>(null) }

    val sidebarContent: @Composable () -> Unit = {
        ServerChannelPanel(
            joinedServers = state.joinedServers,
            allServers = state.allServers,
            selectedServer = state.selectedServer,
            channels = state.serverChannels,
            selectedChannelId = state.selectedChannel?.id,
            connectedVoiceChannelId = state.voiceState.connectedChannelId,
            currentUser = currentUser,
            lowRamMode = state.prefs.lowRamMode,
            onSelectServer = onSelectServer,
            onSelectChannel = { id ->
                onSelectChannel(id)
                scope.launch { drawerState.close() }
            },
            onCreateServer = onCreateServer,
            onJoinServer = onJoinServer,
            onJoinByCode = onJoinByCode,
            onCreateChannel = onCreateChannel,
            onOpenSettings = {
                scope.launch { drawerState.close() }
                onNavigate(AppScreen.SETTINGS)
            },
            onOpenProfile = {
                scope.launch { drawerState.close() }
                onNavigate(AppScreen.PROFILE_EDIT)
            },
            onOpenPremium = {
                scope.launch { drawerState.close() }
                onNavigate(AppScreen.PREMIUM)
            }
        )
    }

    val activeChannel = state.selectedChannel
    val mainContent: @Composable (Boolean) -> Unit = { showMenuButton ->
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        navigationIcon = {
                            if (showMenuButton && state.activeMainTab == MainTab.SERVERS) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_servers_drawer_button")
                                ) {
                                    Icon(Icons.Rounded.Menu, contentDescription = strings.servers)
                                }
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                when (state.activeMainTab) {
                                    MainTab.REELS -> {
                                        Icon(
                                            imageVector = Icons.Rounded.VideoLibrary,
                                            contentDescription = null,
                                            tint = DardaCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = strings.tabReels,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    MainTab.MESSAGES -> {
                                        Icon(
                                            imageVector = Icons.Rounded.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = DardaCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (strings.isArabic) "الرسائل" else "Messages",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    MainTab.CONTESTS -> {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = DardaCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (strings.isArabic) "المسابقات" else "Contests",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    MainTab.AI_ASSISTANT -> {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = DardaCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = if (strings.isArabic) "المساعد الذكي" else "AI Assistant",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    MainTab.SERVERS -> {
                                        val isVoice = activeChannel?.type == ChannelType.VOICE.key
                                        Icon(
                                            imageVector = if (isVoice) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Tag,
                                            contentDescription = null,
                                            tint = if (isVoice) StatusOnline else DardaCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = activeChannel?.name ?: strings.appName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        },
                        actions = {
                            if (state.prefs.lowRamMode) {
                                PremiumBadgePill(text = strings.lowRamActiveChip)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            // Quick Online/Offline chip for testing Premium Offline Queue
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (state.isEffectivelyOnline) StatusOnline.copy(alpha = 0.16f) else WarningAmber.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .testTag("topbar_online_toggle")
                                    .clickable { onToggleOfflineSim(!state.prefs.simulatedOffline) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.isEffectivelyOnline) Icons.Rounded.Wifi else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = if (state.isEffectivelyOnline) StatusOnline else WarningAmber,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    if (state.queuedCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(WarningAmber),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = state.queuedCount.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onNavigate(AppScreen.SETTINGS) },
                                modifier = Modifier.testTag("topbar_settings_button")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = strings.settings)
                            }
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    state.visibleAnnouncement?.let { ann ->
                        AnnouncementBannerBar(
                            announcement = ann,
                            onDismiss = { onDismissAnnouncement(ann.id) }
                        )
                    }
                }
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = DardaCrimson,
                            indicatorColor = DardaCrimson,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val tabs = listOf(
                            Triple(
                                MainTab.SERVERS,
                                if (strings.isArabic) "السيرفرات" else "Servers",
                                Icons.Rounded.Forum
                            ),
                            Triple(
                                MainTab.MESSAGES,
                                if (strings.isArabic) "الرسائل" else "Messages",
                                Icons.Rounded.ChatBubbleOutline
                            ),
                            Triple(
                                MainTab.REELS,
                                if (strings.isArabic) "ريلز" else "Reels",
                                Icons.Rounded.VideoLibrary
                            ),
                            Triple(
                                MainTab.CONTESTS,
                                if (strings.isArabic) "مسابقات" else "Contests",
                                Icons.Rounded.EmojiEvents
                            ),
                            Triple(
                                MainTab.AI_ASSISTANT,
                                "AI",
                                Icons.Rounded.AutoAwesome
                            )
                        )
                        tabs.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = state.activeMainTab == tab,
                                onClick = { onSelectMainTab(tab) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = navColors,
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (state.activeMainTab) {
                    MainTab.REELS -> {
                        ReelsScreen(
                            reels = state.reels,
                            allComments = state.reelComments,
                            servers = state.allServers,
                            channels = state.allChannels,
                            lowRamMode = state.prefs.lowRamMode,
                            onToggleLike = onToggleReelLike,
                            onAddComment = onAddReelComment,
                            onShareToRoom = onShareReelToRoom,
                            onAddReel = onAddReel,
                            onOpenAiGenerator = onOpenAiReelGenerator,
                            onNarrateScene = onNarrateReelScene,
                            onStopNarration = onStopReelNarration,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.MESSAGES -> {
                        MessagesScreen(
                            currentUser = currentUser,
                            allUsers = state.allUsers,
                            notes = state.notes,
                            musicTracks = state.musicTracks,
                            directMessages = state.directMessages,
                            lowRamMode = state.prefs.lowRamMode,
                            onPostNote = onPostNote,
                            onDeleteNote = onDeleteNote,
                            onPreviewTrack = { track -> onPreviewMusicTrack(track, "", 0) },
                            onStopAudio = onStopStoryAudio,
                            onSendDirectMessage = onSendDirectMessage,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.CONTESTS -> {
                        ContestsScreen(
                            contests = state.contests,
                            onToggleJoin = onToggleJoinContest,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.AI_ASSISTANT -> {
                        AiAssistantScreen(
                            messages = state.aiChatMessages,
                            streamingReply = state.aiStreamingReply,
                            isLoading = state.aiIsLoading,
                            errorMessage = state.aiError,
                            onSendPrompt = onSendAiPrompt,
                            onClearChat = onClearAiChat,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    MainTab.SERVERS -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            StoriesBar(
                                stories = state.stories,
                                currentUser = currentUser,
                                lowRamMode = state.prefs.lowRamMode,
                                onCreateStory = { showCreateStoryDialog = true },
                                onOpenStory = { idx -> activeStoryViewerIndex = idx }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when {
                                    activeChannel == null -> {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(strings.noMessagesYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    activeChannel.type == ChannelType.VOICE.key -> {
                                        VoiceRoomContent(
                                            channel = activeChannel,
                                            participants = state.voiceParticipants,
                                            currentUser = currentUser,
                                            voiceState = state.voiceState,
                                            micLevel = state.micLevel,
                                            lowRamMode = state.prefs.lowRamMode,
                                            onMicPermissionResult = onMicPermissionResult,
                                            onJoinVoice = { onJoinVoice(activeChannel.id) },
                                            onDisconnectVoice = onDisconnectVoice,
                                            onToggleMute = onToggleMute,
                                            onToggleDeafen = onToggleDeafen,
                                            onRefreshDevices = onRefreshDevices,
                                            onSelectDevice = onSelectDevice,
                                            onToggleHdAudio = onToggleHdAudio,
                                            onToggleScreenShare = onToggleScreenShare,
                                            onOpenPremium = { onNavigate(AppScreen.PREMIUM) }
                                        )
                                    }
                                    else -> {
                                        ChatRoomContent(
                                            channel = activeChannel,
                                            messages = state.channelMessages,
                                            currentUser = currentUser,
                                            isOnline = state.isEffectivelyOnline,
                                            queuedCount = state.queuedCount,
                                            lowRamMode = state.prefs.lowRamMode,
                                            pendingAttachment = state.pendingAttachment,
                                            onSendMessage = onSendMessage,
                                            onDeleteMessage = onDeleteMessage,
                                            onPickAttachment = onPickAttachment,
                                            onClearAttachment = onClearAttachment,
                                            onReconnectAndFlush = onReconnectAndFlush,
                                            onOpenPremium = { onNavigate(AppScreen.PREMIUM) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 700.dp
        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .width(300.dp)
                        .fillMaxHeight()
                ) {
                    sidebarContent()
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Box(modifier = Modifier.weight(1f)) {
                    mainContent(false)
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(300.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        sidebarContent()
                    }
                }
            ) {
                mainContent(true)
            }
        }
    }

    if (showCreateStoryDialog) {
        CreateStoryDialog(
            musicTracks = state.musicTracks,
            onDismiss = { showCreateStoryDialog = false },
            onPreviewTrack = onPreviewMusicTrack,
            onStopPreview = onStopStoryAudio,
            onPostStory = { mediaType, mediaUri, textContent, bgHex, gradientEndHex, fontStyle, textColorHex, stickersCsv, track, customAudioUri, clipStartSec ->
                onCreateStory(
                    mediaType,
                    mediaUri,
                    textContent,
                    bgHex,
                    gradientEndHex,
                    fontStyle,
                    textColorHex,
                    stickersCsv,
                    track,
                    customAudioUri,
                    clipStartSec
                )
                showCreateStoryDialog = false
            }
        )
    }

    if (state.showAiReelGenDialog) {
        AiReelGeneratorDialog(
            isGenerating = state.aiReelGenLoading,
            errorMessage = state.aiReelGenError,
            onDismiss = onDismissAiReelGenerator,
            onGenerate = onGenerateAiReel
        )
    }

    activeStoryViewerIndex?.let { startIndex ->
        if (state.stories.isNotEmpty()) {
            StoryViewerDialog(
                stories = state.stories,
                initialIndex = startIndex,
                currentUserId = currentUser.id,
                lowRamMode = state.prefs.lowRamMode,
                onDismiss = { activeStoryViewerIndex = null },
                onMarkViewed = onMarkStoryViewed,
                onPlayStoryAudio = onPlayStoryAudio,
                onToggleMuteAudio = onToggleStoryAudioMute,
                onStopAudio = onStopStoryAudio,
                onQuickEmojiReply = { story, emoji ->
                    onQuickStoryReply(story, emoji)
                    activeStoryViewerIndex = null
                },
                onDeleteStory = { storyId ->
                    onDeleteStory(storyId)
                    activeStoryViewerIndex = null
                }
            )
        }
    }
}
