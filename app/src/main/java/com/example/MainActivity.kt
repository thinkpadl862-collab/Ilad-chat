package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.model.AppScreen
import com.example.data.model.MainTab
import com.example.ui.DardaViewModel
import com.example.ui.UiEvent
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.arabicStrings
import com.example.ui.i18n.englishStrings
import com.example.ui.screens.AiReelGeneratorDialog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DeveloperPanelScreen
import com.example.ui.screens.MainShellScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProfileEditScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DardaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            DardaApp()
        }
    }
}

@Composable
fun DardaApp(vm: DardaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val strings = if (state.prefs.isArabicRtl) arabicStrings else englishStrings
    val currentStrings by rememberUpdatedState(strings)
    val layoutDirection = if (state.prefs.isArabicRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            val s = currentStrings
            val msg = when (event) {
                is UiEvent.Toast -> when (event.messageKey) {
                    "queued" -> s.queuedToast
                    "flushed" -> "${s.flushedToastPrefix} ${event.count} ${s.flushedToastSuffix}"
                    "profile_saved" -> s.profileSaved
                    "premium_activated" -> s.premiumActivatedMsg
                    "server_joined" -> s.serverJoinedMsg
                    "server_created" -> s.serverCreatedMsg
                    "plan_updated" -> s.premiumActivatedMsg
                    "playing_voice_alert" -> s.modPlayingVoiceToast
                    "word_added" -> s.modWordAddedToast
                    "words_reset" -> s.modWordsResetToast
                    "whatsapp_saved" -> s.modWhatsAppSavedToast
                    "reel_shared" -> s.reelSharedToast
                    "story_posted" -> s.storyPostedToast
                    "story_reply_sent" -> if (s.isArabic) "تصيفط الرد على الستوري!" else "Story reply sent!"
                    "ai_reel_created" -> if (s.isArabic) "تولّد ونُشر AI Reel جديد!" else "New AI Reel generated & published!"
                    "contest_joined" -> if (s.isArabic) "تمت المشاركة فـ المسابقة بنجاح!" else "Joined the contest!"
                    "note_posted" -> if (s.isArabic) "تنشر Note جديد (24 ساعة)" else "24h Note posted!"
                    "post_published" -> if (s.isArabic) "تنشر المنشور فـ البروفايل!" else "Post published to profile!"
                    "followers_20m_unlocked" -> if (s.isArabic) "مبروك! تفعّل 20M متابع + التوثيق!" else "Unlocked 20M followers & verified badge!"
                    else -> event.messageKey
                }
                is UiEvent.ErrorToast -> when (event.messageKey) {
                    "invalid_invite" -> s.invalidInvite
                    "file_too_large" -> s.fileTooLargeTitle
                    "offline_free_locked" -> s.offlineFreeLocked
                    "username_taken" -> s.authErrTaken
                    "message_blocked" -> s.msgBlockedToast
                    else -> event.messageKey
                }
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        DardaTheme(darkTheme = state.prefs.isDarkMode) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (state.currentScreen) {
                    AppScreen.AUTH -> {
                        AuthScreen(
                            isArabic = state.prefs.isArabicRtl,
                            authErrorCode = state.authErrorCode,
                            onToggleLanguage = vm::toggleArabicRtl,
                            onLogin = vm::login,
                            onSignUp = vm::signUp,
                            onDemoLogin = vm::demoLogin,
                            onClearError = vm::clearAuthError
                        )
                    }

                    AppScreen.MAIN -> {
                        MainShellScreen(
                            state = state,
                            onSelectServer = vm::selectServer,
                            onSelectChannel = vm::selectChannel,
                            onCreateServer = vm::createServer,
                            onJoinServer = vm::joinServer,
                            onJoinByCode = vm::joinServerByCode,
                            onCreateChannel = vm::createChannel,
                            onSendMessage = vm::sendMessage,
                            onDeleteMessage = vm::deleteMessage,
                            onPickAttachment = vm::attachPickedMedia,
                            onClearAttachment = vm::clearPendingAttachment,
                            onToggleOfflineSim = vm::toggleSimulatedOffline,
                            onReconnectAndFlush = vm::reconnectAndFlushQueue,
                            onMicPermissionResult = vm::onMicPermissionResult,
                            onJoinVoice = vm::joinVoiceChannel,
                            onDisconnectVoice = vm::disconnectVoice,
                            onToggleMute = vm::toggleMute,
                            onToggleDeafen = vm::toggleDeafen,
                            onRefreshDevices = vm::refreshAudioDevices,
                            onSelectDevice = vm::selectAudioDevice,
                            onToggleHdAudio = vm::toggleHdAudio,
                            onToggleScreenShare = vm::toggleScreenShare1080p,
                            onNavigate = vm::navigateTo,
                            onDismissAnnouncement = vm::dismissAnnouncementLocally,
                            onSelectMainTab = vm::selectMainTab,
                            onToggleReelLike = vm::toggleReelLike,
                            onAddReelComment = vm::addReelComment,
                            onShareReelToRoom = vm::shareReelToRoom,
                            onAddReel = { title, creator, category, url, caption ->
                                vm.upsertReel(null, title, creator, category, url, caption)
                            },
                            onOpenAiReelGenerator = vm::openAiReelGenerator,
                            onDismissAiReelGenerator = vm::dismissAiReelGenerator,
                            onGenerateAiReel = vm::generateAiReel,
                            onNarrateReelScene = vm::narrateReelScene,
                            onStopReelNarration = vm::stopReelNarration,
                            onCreateStory = vm::createStory,
                            onMarkStoryViewed = vm::markStoryViewed,
                            onPlayStoryAudio = vm::playStoryAudio,
                            onPreviewMusicTrack = vm::previewMusicTrack,
                            onToggleStoryAudioMute = vm::setStoryAudioMuted,
                            onStopStoryAudio = vm::stopStoryAudio,
                            onQuickStoryReply = vm::sendQuickStoryReply,
                            onDeleteStory = vm::deleteStory,
                            onPostNote = vm::postNote,
                            onDeleteNote = vm::deleteNote,
                            onSendDirectMessage = vm::sendDirectMessage,
                            onToggleJoinContest = vm::toggleJoinContest,
                            onSendAiPrompt = vm::sendAiAssistantPrompt,
                            onClearAiChat = vm::clearAiAssistantChat
                        )
                    }

                    AppScreen.SETTINGS -> {
                        state.currentUser?.let { user ->
                            SettingsScreen(
                                user = user,
                                prefs = state.prefs,
                                onBack = vm::navigateBack,
                                onToggleArabic = vm::toggleArabicRtl,
                                onToggleLowRam = vm::toggleLowRamMode,
                                onToggleDarkMode = vm::toggleDarkMode,
                                onToggleSimulatedOffline = vm::toggleSimulatedOffline,
                                onOpenProfile = { vm.navigateTo(AppScreen.PROFILE_EDIT) },
                                onOpenPremium = { vm.navigateTo(AppScreen.PREMIUM) },
                                onTryUnlockDeveloper = vm::tryUnlockDeveloper,
                                onLogout = vm::logout
                            )
                        }
                    }

                    AppScreen.PREMIUM -> {
                        state.currentUser?.let { user ->
                            PremiumScreen(
                                user = user,
                                lowRamMode = state.prefs.lowRamMode,
                                onBack = vm::navigateBack,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }

                    AppScreen.PROFILE_EDIT -> {
                        state.currentUser?.let { user ->
                            ProfileEditScreen(
                                user = user,
                                userPosts = state.profilePosts.filter { it.userId == user.id },
                                userReels = state.reels.filter { it.ownerUserId == user.id },
                                lowRamMode = state.prefs.lowRamMode,
                                onBack = vm::navigateBack,
                                onSave = vm::saveProfile,
                                onOpenPremium = { vm.navigateTo(AppScreen.PREMIUM) },
                                onTryUnlock20M = vm::tryUnlock20MFollowers,
                                onPublishPost = vm::publishProfilePost,
                                onOpenPublishReelAi = vm::openAiReelGenerator,
                                onOpenReelsTab = {
                                    vm.selectMainTab(MainTab.REELS)
                                    vm.navigateBack()
                                }
                            )
                            if (state.showAiReelGenDialog) {
                                AiReelGeneratorDialog(
                                    isGenerating = state.aiReelGenLoading,
                                    errorMessage = state.aiReelGenError,
                                    onDismiss = vm::dismissAiReelGenerator,
                                    onGenerate = vm::generateAiReel
                                )
                            }
                        }
                    }

                    AppScreen.DEVELOPER -> {
                        DeveloperPanelScreen(
                            users = state.allUsers,
                            servers = state.allServers,
                            channels = state.allChannels,
                            messages = state.allMessages,
                            activeAnnouncement = state.activeAnnouncement,
                            violationReports = state.violationReports,
                            blockedWords = state.blockedWords,
                            whatsappAlertNumber = state.prefs.whatsappAlertNumber,
                            reels = state.reels.filterNot { it.id.startsWith("ai_") },
                            musicTracks = state.musicTracks,
                            contests = state.contests,
                            onBack = vm::navigateBack,
                            onSetUserPlan = vm::setPlanForUser,
                            onPublishBanner = vm::publishGlobalAnnouncement,
                            onClearBanner = vm::clearGlobalAnnouncement,
                            onSaveWhatsAppNumber = vm::saveWhatsAppAlertNumber,
                            onAddBlockedWord = vm::addBlockedWord,
                            onRemoveBlockedWord = vm::removeBlockedWord,
                            onResetBlockedWords = vm::resetBlockedWords,
                            onPlayVoiceAlert = vm::playVoiceAlert,
                            onDeleteReport = vm::deleteViolationReport,
                            onClearAllReports = vm::clearAllViolationReports,
                            onUpsertReel = vm::upsertReel,
                            onDeleteReel = vm::deleteReel,
                            onUpsertTrack = vm::upsertMusicTrack,
                            onDeleteTrack = vm::deleteMusicTrack,
                            onUpsertContest = vm::upsertContest,
                            onDeleteContest = vm::deleteContest,
                            onPreviewTrack = { track -> vm.previewMusicTrack(track) },
                            onStopPreview = vm::stopStoryAudio,
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 16.dp)
                )
            }
        }
    }
}
