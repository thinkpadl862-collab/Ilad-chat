package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AnnouncementEntity
import com.example.data.local.ChannelEntity
import com.example.data.local.ContestEntity
import com.example.data.local.MessageEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ReelEntity
import com.example.data.local.ServerEntity
import com.example.data.local.UserEntity
import com.example.data.local.ViolationReportEntity
import com.example.data.model.ChannelType
import com.example.data.model.PremiumPlan
import com.example.data.model.UserStatus
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.parseHexColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.StatusOnline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperPanelScreen(
    users: List<UserEntity>,
    servers: List<ServerEntity>,
    channels: List<ChannelEntity>,
    messages: List<MessageEntity>,
    activeAnnouncement: AnnouncementEntity?,
    violationReports: List<ViolationReportEntity>,
    blockedWords: List<String>,
    whatsappAlertNumber: String,
    reels: List<ReelEntity>,
    musicTracks: List<MusicTrackEntity>,
    contests: List<ContestEntity>,
    onBack: () -> Unit,
    onSetUserPlan: (String, PremiumPlan) -> Unit,
    onPublishBanner: (String) -> Unit,
    onClearBanner: () -> Unit,
    onSaveWhatsAppNumber: (String) -> Unit,
    onAddBlockedWord: (String) -> Unit,
    onRemoveBlockedWord: (String) -> Unit,
    onResetBlockedWords: () -> Unit,
    onPlayVoiceAlert: (ViolationReportEntity) -> Unit,
    onDeleteReport: (String) -> Unit,
    onClearAllReports: () -> Unit,
    onUpsertReel: (String?, String, String, String, String, String) -> Unit,
    onDeleteReel: (String) -> Unit,
    onUpsertTrack: (String?, String, String, String, String, Int) -> Unit,
    onDeleteTrack: (String) -> Unit,
    onUpsertContest: (String?, String, String, String, String) -> Unit,
    onDeleteContest: (String) -> Unit,
    onPreviewTrack: (MusicTrackEntity) -> Unit,
    onStopPreview: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    BackHandler { onBack() }

    var activeTab by remember { mutableIntStateOf(0) }
    var announcementDraft by remember { mutableStateOf(activeAnnouncement?.text ?: "") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = DardaCrimson)
                        Text(strings.devPanelTitle, fontWeight = FontWeight.Bold)
                        PremiumBadgePill(text = "1946")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dev_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Scrollable Tabs (fits all 5 tabs comfortably on narrow phones)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    strings.devTabUsers,
                    strings.devTabServers,
                    strings.devTabBanner,
                    if (violationReports.isNotEmpty()) "${strings.devTabAlerts} (${violationReports.size})" else strings.devTabAlerts,
                    strings.devTabMedia,
                    if (strings.isArabic) "المسابقات" else "Contests"
                ).forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) DardaCrimson else Color.Transparent)
                            .testTag("dev_tab_$idx")
                            .clickable { activeTab = idx }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    Text(
                        text = "${strings.devMembersTitle} (${users.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(users, key = { it.id }) { u ->
                            val plan = PremiumPlan.fromKey(u.premiumPlan).takeIf { u.hasActivePremium } ?: PremiumPlan.NONE
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        UserAvatar(
                                            displayName = u.displayName,
                                            colorHex = u.avatarColorHex,
                                            size = 40.dp,
                                            status = UserStatus.fromKey(u.status)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(u.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "@${u.username}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        PremiumBadgePill(
                                            text = if (plan.isPremium) "${plan.priceDh} DH" else "FREE",
                                            isGold = plan.isPremium
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PlanQuickChip("20 DH", plan == PremiumPlan.MONTH_1, Modifier.weight(1f)) {
                                            onSetUserPlan(u.id, PremiumPlan.MONTH_1)
                                        }
                                        PlanQuickChip("30 DH", plan == PremiumPlan.MONTH_2, Modifier.weight(1f)) {
                                            onSetUserPlan(u.id, PremiumPlan.MONTH_2)
                                        }
                                        PlanQuickChip("200 DH", plan == PremiumPlan.YEAR_1, Modifier.weight(1f)) {
                                            onSetUserPlan(u.id, PremiumPlan.YEAR_1)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .clickable { onSetUserPlan(u.id, PremiumPlan.NONE) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = strings.devRevoke,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DardaCrimson,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(servers, key = { it.id }) { srv ->
                            val srvChannels = channels.filter { it.serverId == srv.id }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(parseHexColor(srv.accentColorHex)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(srv.shortCode, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(srv.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "CODE: ${srv.inviteCode} · ${srvChannels.size} ${strings.devRoomsCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = DardaCrimson
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    srvChannels.forEach { ch ->
                                        val isVoice = ch.type == ChannelType.VOICE.key
                                        val msgCount = messages.count { it.channelId == ch.id }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isVoice) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Tag,
                                                contentDescription = null,
                                                tint = if (isVoice) StatusOnline else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(ch.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                            Text(
                                                text = if (isVoice) "${ch.bitrateKbps} kbps" else "$msgCount msgs",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (activeAnnouncement != null) DardaCrimson.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (activeAnnouncement != null) DardaCrimson else MaterialTheme.colorScheme.outline,
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = DardaCrimson)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.devActiveBanner, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = activeAnnouncement?.text ?: strings.devNoBanner,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = announcementDraft,
                            onValueChange = { announcementDraft = it },
                            label = { Text(strings.globalAnnouncement) },
                            placeholder = { Text(strings.devAnnouncementHint) },
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dev_announcement_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onPublishBanner(announcementDraft) },
                                enabled = announcementDraft.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("dev_publish_banner_button")
                            ) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.devPublishBanner, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onClearBanner()
                                    announcementDraft = ""
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.devClearBanner, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.devClearBanner)
                            }
                        }
                    }
                }

                3 -> {
                    DeveloperModerationTab(
                        reports = violationReports,
                        blockedWords = blockedWords,
                        whatsappAlertNumber = whatsappAlertNumber,
                        onSaveWhatsAppNumber = onSaveWhatsAppNumber,
                        onAddBlockedWord = onAddBlockedWord,
                        onRemoveBlockedWord = onRemoveBlockedWord,
                        onResetBlockedWords = onResetBlockedWords,
                        onPlayVoiceAlert = onPlayVoiceAlert,
                        onDeleteReport = onDeleteReport,
                        onClearAllReports = onClearAllReports,
                        onShareFeedback = onShowMessage,
                        modifier = Modifier.weight(1f)
                    )
                }

                4 -> {
                    DeveloperMediaTab(
                        reels = reels,
                        musicTracks = musicTracks,
                        onUpsertReel = onUpsertReel,
                        onDeleteReel = onDeleteReel,
                        onUpsertTrack = onUpsertTrack,
                        onDeleteTrack = onDeleteTrack,
                        onPreviewTrack = onPreviewTrack,
                        onStopPreview = onStopPreview,
                        modifier = Modifier.weight(1f)
                    )
                }

                5 -> {
                    DeveloperContestsTab(
                        contests = contests,
                        onUpsertContest = onUpsertContest,
                        onDeleteContest = onDeleteContest,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanQuickChip(
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isActive) PremiumGold else MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
            .height(40.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                color = if (isActive) Color.Black else MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
