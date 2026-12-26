package com.example.ui.screens

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.ChannelEntity
import com.example.data.local.ReelCommentEntity
import com.example.data.local.ReelEntity
import com.example.data.local.ServerEntity
import com.example.data.model.ChannelType
import com.example.data.model.ReelCategories
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.formatTime
import com.example.ui.components.parseHexColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold

@Composable
fun ReelsScreen(
    reels: List<ReelEntity>,
    allComments: List<ReelCommentEntity>,
    servers: List<ServerEntity>,
    channels: List<ChannelEntity>,
    lowRamMode: Boolean,
    onToggleLike: (ReelEntity) -> Unit,
    onAddComment: (String, String) -> Unit,
    onShareToRoom: (ReelEntity, ServerEntity, ChannelEntity) -> Unit,
    onAddReel: (String, String, String, String, String) -> Unit,
    onOpenAiGenerator: () -> Unit,
    onNarrateScene: (String) -> Unit,
    onStopNarration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf(ReelCategories.ALL) }
    var isMuted by remember { mutableStateOf(false) }
    var commentTargetReel by remember { mutableStateOf<ReelEntity?>(null) }
    var shareTargetReel by remember { mutableStateOf<ReelEntity?>(null) }
    var showAddReelDialog by remember { mutableStateOf(false) }

    val filteredReels = remember(reels, selectedCategory) {
        if (selectedCategory == ReelCategories.ALL) reels
        else reels.filter { it.category == selectedCategory }
    }

    DisposableEffect(Unit) {
        onDispose { onStopNarration() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0D))
    ) {
        // Category Filter Pills + Add Reel button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ReelCategories.filterList) { category ->
                    val selected = selectedCategory == category
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .height(40.dp)
                            .border(
                                1.dp,
                                if (selected) DardaCrimson else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(20.dp)
                            )
                            .testTag("reel_filter_$category")
                            .clickable { selectedCategory = category }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = onOpenAiGenerator,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PremiumGold)
                    .testTag("generate_ai_reel_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = if (strings.isArabic) "توليد Reel بالذكاء الاصطناعي" else "Generate AI Reel",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = { showAddReelDialog = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(DardaCrimson)
                    .testTag("add_reel_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.reelsAddBtn,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Compact AI Reel generator banner pill + live clip count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141418))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (strings.isArabic) "${filteredReels.size} ريل قابل للتشغيل" else "${filteredReels.size} playable reels",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = JetBrainsMonoFamily,
                color = Color.White.copy(alpha = 0.78f)
            )
            Surface(
                color = DardaCrimson.copy(alpha = 0.22f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .border(1.dp, DardaCrimson.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenAiGenerator)
                    .testTag("ai_reel_banner_cta")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = if (strings.isArabic) "+ توليد Reel بالذكاء الاصطناعي" else "+ Generate AI Reel",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (filteredReels.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(44.dp))
                    Text(strings.reelsEmpty, color = Color.White.copy(alpha = 0.7f))
                }
            }
        } else {
            val pagerState = rememberPagerState(
                initialPage = 0,
                pageCount = { filteredReels.size }
            )
            androidx.compose.runtime.LaunchedEffect(selectedCategory) {
                pagerState.scrollToPage(0)
            }
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val reel = filteredReels[page]
                val isCurrentPage = pagerState.settledPage == page
                val commentCount = allComments.count { it.reelId == reel.id }
                ReelCardPage(
                    reel = reel,
                    commentCount = commentCount,
                    isCurrentPage = isCurrentPage,
                    isMuted = isMuted,
                    lowRamMode = lowRamMode,
                    onToggleMute = {
                        val nextMuted = !isMuted
                        isMuted = nextMuted
                        if (nextMuted) onStopNarration()
                    },
                    onToggleLike = { onToggleLike(reel) },
                    onOpenComments = { commentTargetReel = reel },
                    onOpenShare = { shareTargetReel = reel },
                    onNarrateScene = { scene ->
                        if (!isMuted && !lowRamMode) onNarrateScene(scene)
                    },
                    onStopNarration = onStopNarration
                )
            }
        }
    }

    commentTargetReel?.let { target ->
        val comments = allComments.filter { it.reelId == target.id }
        ReelCommentsDialog(
            reel = target,
            comments = comments,
            onDismiss = { commentTargetReel = null },
            onSubmit = { text -> onAddComment(target.id, text) }
        )
    }

    shareTargetReel?.let { target ->
        ShareReelToRoomDialog(
            reel = target,
            servers = servers,
            channels = channels.filter { it.type == ChannelType.TEXT.key },
            onDismiss = { shareTargetReel = null },
            onSelectRoom = { srv, ch ->
                onShareToRoom(target, srv, ch)
                shareTargetReel = null
            }
        )
    }

    if (showAddReelDialog) {
        AddReelDialog(
            onDismiss = { showAddReelDialog = false },
            onAdd = { title, creator, category, url, caption ->
                onAddReel(title, creator, category, url, caption)
                showAddReelDialog = false
            }
        )
    }
}

@Composable
private fun ReelCardPage(
    reel: ReelEntity,
    commentCount: Int,
    isCurrentPage: Boolean,
    isMuted: Boolean,
    lowRamMode: Boolean,
    onToggleMute: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenShare: () -> Unit,
    onNarrateScene: (String) -> Unit,
    onStopNarration: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val accent = parseHexColor(reel.accentColorHex)
    var userManuallyStartedLowRam by remember(reel.id) { mutableStateOf(false) }
    var isAiPaused by remember(reel.id) { mutableStateOf(false) }

    val canAutoPlayVideo = (reel.sourceType == "MP4" || reel.sourceType == "LOCAL") &&
        reel.videoUrl.isNotBlank() &&
        isCurrentPage &&
        (!lowRamMode || userManuallyStartedLowRam)

    val isAiAnimated = reel.sourceType == "AI_ANIM" || (reel.videoUrl.isBlank() && reel.sourceType == "SAMPLE")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.55f),
                        Color(0xFF141418),
                        Color(0xFF0A0A0D)
                    )
                )
            )
    ) {
        if (isAiAnimated) {
            AiReelAnimatedPlayer(
                reel = reel,
                isCurrentPage = isCurrentPage,
                isPaused = isAiPaused,
                lowRamMode = lowRamMode,
                onTogglePause = {
                    val next = !isAiPaused
                    isAiPaused = next
                    if (next) onStopNarration()
                },
                onSceneChanged = onNarrateScene,
                modifier = Modifier.fillMaxSize()
            )
        } else if (canAutoPlayVideo) {
            var mediaPlayerRef by remember(reel.id) { mutableStateOf<MediaPlayer?>(null) }
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(reel.videoUrl))
                        setOnPreparedListener { mp ->
                            mediaPlayerRef = mp
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            start()
                        }
                    }
                },
                update = { view ->
                    try {
                        val vol = if (isMuted) 0f else 1f
                        mediaPlayerRef?.setVolume(vol, vol)
                        if (isCurrentPage) {
                            if (!view.isPlaying) view.start()
                        } else {
                            if (view.isPlaying) view.pause()
                        }
                    } catch (_: Exception) {
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            DisposableEffect(reel.id) {
                onDispose {
                    mediaPlayerRef = null
                }
            }
        } else {
            // Styled 9:16 creator card / embed preview for Sample, YouTube Shorts, Instagram Reels, or paused Low-RAM MP4
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(2.dp, DardaCrimson, CircleShape)
                        .clickable {
                            when {
                                (reel.sourceType == "MP4" || reel.sourceType == "LOCAL") && reel.videoUrl.isNotBlank() -> {
                                    userManuallyStartedLowRam = true
                                }
                                reel.videoUrl.isNotBlank() -> {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reel.videoUrl)))
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (reel.sourceType == "YOUTUBE" || reel.sourceType == "INSTAGRAM") {
                            Icons.AutoMirrored.Rounded.OpenInNew
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }

                PremiumBadgePill(
                    text = when (reel.sourceType) {
                        "YOUTUBE" -> "YOUTUBE SHORTS"
                        "INSTAGRAM" -> "INSTAGRAM REEL"
                        "MP4" -> "DIRECT MP4"
                        "LOCAL" -> "LOCAL VIDEO"
                        else -> "PREVIEW CARD"
                    },
                    isGold = reel.sourceType == "YOUTUBE" || reel.sourceType == "INSTAGRAM"
                )

                Text(
                    text = reel.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                if (lowRamMode && (reel.sourceType == "MP4" || reel.sourceType == "LOCAL") && reel.videoUrl.isNotBlank()) {
                    Text(
                        text = strings.reelsLowRamPaused,
                        style = MaterialTheme.typography.labelMedium,
                        color = PremiumGold
                    )
                } else if (reel.sourceType == "YOUTUBE" || reel.sourceType == "INSTAGRAM") {
                    Button(
                        onClick = {
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(reel.videoUrl)))
                            } catch (_: Exception) {
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.reelsWatchExternal, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bottom Gradient Scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                )
        )

        // Creator Metadata (Bottom Start)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 84.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Movie, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = reel.creatorName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                PremiumBadgePill(text = reel.category, isGold = false)
            }
            Text(
                text = reel.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (reel.caption.isNotBlank()) {
                Text(
                    text = reel.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Action Rail (Bottom End)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ReelActionIcon(
                icon = if (reel.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = reel.likesCount.toString(),
                tint = if (reel.isLikedByMe) DardaCrimson else Color.White,
                onClick = onToggleLike
            )
            ReelActionIcon(
                icon = Icons.Rounded.ChatBubbleOutline,
                label = commentCount.toString(),
                tint = Color.White,
                onClick = onOpenComments
            )
            ReelActionIcon(
                icon = Icons.Rounded.Share,
                label = strings.reelsShareBtn,
                tint = Color.White,
                onClick = onOpenShare
            )
            ReelActionIcon(
                icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                label = if (isMuted) strings.unmuteMic else strings.muteMic,
                tint = if (isMuted) DardaCrimson else Color.White,
                onClick = onToggleMute
            )
        }
    }
}

@Composable
private fun ReelActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.50f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontFamily = JetBrainsMonoFamily
        )
    }
}

@Composable
private fun ReelCommentsDialog(
    reel: ReelEntity,
    comments: List<ReelCommentEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var draft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.reelsCommentsTitle} (${comments.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Text(strings.noMessagesYet, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(comments, key = { it.id }) { c ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(c.authorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    Text(formatTime(c.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(c.content, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text(strings.reelsCommentHint) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSubmit(draft)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank(),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DardaCrimson)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.send, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun ShareReelToRoomDialog(
    reel: ReelEntity,
    servers: List<ServerEntity>,
    channels: List<ChannelEntity>,
    onDismiss: () -> Unit,
    onSelectRoom: (ServerEntity, ChannelEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.reelsShareRoomTitle) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(channels, key = { it.id }) { ch ->
                    val srv = servers.firstOrNull { it.id == ch.serverId }
                    if (srv != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectRoom(srv, ch) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("#${ch.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(srv.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(strings.send, color = DardaCrimson, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun AddReelDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var creator by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ReelCategories.BILAL_FRAYHA) }
    var url by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            url = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.reelsAddBtn) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(strings.reelsTitleLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = creator, onValueChange = { creator = it }, label = { Text(strings.reelsCreatorLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ReelCategories.creatorCategories) { cat ->
                            val selected = category == cat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .height(38.dp)
                                    .clickable {
                                        category = cat
                                        if (creator.isBlank()) creator = cat
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text(cat, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text(strings.reelsUrlHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.reelsPickLocalVideo)
                }
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text(strings.reelsCaptionLabel) }, maxLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        title.trim().ifEmpty { "$category Clip" },
                        creator.trim().ifEmpty { category },
                        category,
                        url.trim(),
                        caption.trim()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson)
            ) {
                Text(strings.create, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
