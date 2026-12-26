package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.MusicTrackEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.data.model.StoryBgPalette
import com.example.data.model.StoryFontStyle
import com.example.data.model.StoryGradientPresets
import com.example.data.model.StoryStickerPalette
import com.example.data.model.StoryTextColorPalette
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTime
import com.example.ui.components.parseHexColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import kotlinx.coroutines.delay

@Composable
fun StoriesBar(
    stories: List<StoryEntity>,
    currentUser: UserEntity,
    lowRamMode: Boolean,
    onCreateStory: () -> Unit,
    onOpenStory: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // "+ Story" circle
            item(key = "add_story") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .width(64.dp)
                        .testTag("add_story_button")
                        .clickable(onClick = onCreateStory)
                ) {
                    Box(modifier = Modifier.size(58.dp)) {
                        UserAvatar(
                            displayName = currentUser.displayName,
                            colorHex = currentUser.avatarColorHex,
                            avatarUrl = currentUser.avatarUrl,
                            size = 56.dp,
                            lowRamMode = lowRamMode
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(DardaCrimson)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = strings.storyAddBtn, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text(
                        text = strings.storyYourLabel,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Active Story circles with red-and-white rings
            items(stories.indices.toList(), key = { stories[it].id }) { index ->
                val story = stories[index]
                val ringBrush = if (!story.isViewed) {
                    Brush.linearGradient(listOf(DardaCrimson, Color.White, DardaCrimson))
                } else {
                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .width(64.dp)
                        .testTag("story_circle_${story.id}")
                        .clickable { onOpenStory(index) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(ringBrush)
                            .padding(2.5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        UserAvatar(
                            displayName = story.displayName,
                            colorHex = story.avatarColorHex,
                            size = 49.dp,
                            lowRamMode = lowRamMode
                        )
                        if (story.musicTitle.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(DardaCrimson),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                            }
                        }
                    }
                    Text(
                        text = story.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CreateStoryDialog(
    musicTracks: List<MusicTrackEntity>,
    onDismiss: () -> Unit,
    onPreviewTrack: (MusicTrackEntity, String, Int) -> Unit,
    onStopPreview: () -> Unit,
    onPostStory: (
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
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    var mediaType by remember { mutableStateOf("TEXT") }
    var mediaUri by remember { mutableStateOf("") }
    var textContent by remember { mutableStateOf("") }
    var bgHex by remember { mutableStateOf(StoryBgPalette.first()) }
    var gradientEndHex by remember { mutableStateOf("") }
    var fontStyle by remember { mutableStateOf(StoryFontStyle.BOLD) }
    var textColorHex by remember { mutableStateOf("#FFFFFF") }
    var selectedStickers by remember { mutableStateOf(listOf<String>()) }
    var selectedTrack by remember { mutableStateOf<MusicTrackEntity?>(musicTracks.firstOrNull()) }
    var customAudioUrl by remember { mutableStateOf("") }
    var clipStartSec by remember { mutableFloatStateOf(0f) }
    var isPreviewing by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            mediaUri = uri.toString()
            mediaType = "IMAGE"
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            mediaUri = uri.toString()
            mediaType = "VIDEO"
        }
    }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            customAudioUrl = uri.toString()
            selectedTrack = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopPreview() }
    }

    AlertDialog(
        onDismissRequest = {
            onStopPreview()
            onDismiss()
        },
        title = { Text(strings.storyCreateTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Media Type Switcher
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Triple("TEXT", strings.storyTextMode, Icons.Rounded.TextFields),
                        Triple("IMAGE", strings.storyImageMode, Icons.Rounded.Image),
                        Triple("VIDEO", strings.storyVideoMode, Icons.Rounded.Videocam)
                    ).forEach { (type, label, icon) ->
                        val active = mediaType == type
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clickable {
                                    mediaType = type
                                    if (type == "IMAGE") {
                                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    } else if (type == "VIDEO") {
                                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                    }
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (active) Color.White else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                            }
                        }
                    }
                }

                // Live Story Editor Preview Card
                val previewBrush = if (gradientEndHex.isNotBlank()) {
                    Brush.verticalGradient(listOf(parseHexColor(bgHex), parseHexColor(gradientEndHex)))
                } else {
                    Brush.verticalGradient(listOf(parseHexColor(bgHex), parseHexColor(bgHex)))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(previewBrush)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (mediaType == "IMAGE" && mediaUri.isNotBlank()) {
                        AsyncImage(
                            model = mediaUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = textContent.ifBlank { strings.storyCaptionHint },
                            color = parseHexColor(textColorHex),
                            fontWeight = when (fontStyle) {
                                StoryFontStyle.BOLD -> FontWeight.ExtraBold
                                StoryFontStyle.CLASSIC -> FontWeight.Medium
                                StoryFontStyle.NEON -> FontWeight.Bold
                                StoryFontStyle.TYPEWRITER -> FontWeight.Normal
                            },
                            fontFamily = when (fontStyle) {
                                StoryFontStyle.CLASSIC -> FontFamily.Serif
                                StoryFontStyle.TYPEWRITER -> JetBrainsMonoFamily
                                else -> FontFamily.Default
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        if (selectedStickers.isNotEmpty()) {
                            Text(selectedStickers.joinToString(" "), fontSize = 20.sp)
                        }
                    }
                }

                // Story Solid & Gradient Backgrounds
                if (mediaType == "TEXT") {
                    Text(if (strings.isArabic) "لون الخلفية" else "Solid Background", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        StoryBgPalette.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(hex))
                                    .border(
                                        if (bgHex == hex && gradientEndHex.isBlank()) 3.dp else 1.dp,
                                        if (bgHex == hex && gradientEndHex.isBlank()) Color.White else MaterialTheme.colorScheme.outline,
                                        CircleShape
                                    )
                                    .clickable {
                                        bgHex = hex
                                        gradientEndHex = ""
                                    }
                            )
                        }
                    }
                    Text(if (strings.isArabic) "تدرجات لونية (Gradients)" else "Gradients", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StoryGradientPresets) { (start, end) ->
                            val active = bgHex == start && gradientEndHex == end
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Brush.horizontalGradient(listOf(parseHexColor(start), parseHexColor(end))))
                                    .border(if (active) 2.dp else 1.dp, if (active) Color.White else MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                    .clickable {
                                        bgHex = start
                                        gradientEndHex = end
                                    }
                            )
                        }
                    }
                } else if (mediaUri.isNotBlank()) {
                    Text(
                        text = "${mediaType}: ${mediaUri.takeLast(28)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = DardaCrimson
                    )
                }

                OutlinedTextField(
                    value = textContent,
                    onValueChange = { textContent = it },
                    label = { Text(strings.storyCaptionHint) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Font Style Selector (Bold / Classic / Neon / Typewriter)
                Text(if (strings.isArabic) "نوع الخط" else "Font Style", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    StoryFontStyle.entries.forEach { st ->
                        val active = fontStyle == st
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clickable { fontStyle = st }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (strings.isArabic) st.labelAr else st.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Text Color Swatches
                Text(if (strings.isArabic) "لون النص" else "Text Color", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StoryTextColorPalette.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    if (textColorHex == hex) 3.dp else 1.dp,
                                    if (textColorHex == hex) DardaCrimson else MaterialTheme.colorScheme.outline,
                                    CircleShape
                                )
                                .clickable { textColorHex = hex }
                        )
                    }
                }

                // Stickers / Emojis Picker
                Text(if (strings.isArabic) "ملصقات وإيموجي" else "Stickers & Emojis", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StoryStickerPalette) { em ->
                        val added = em in selectedStickers
                        Surface(
                            shape = CircleShape,
                            color = if (added) DardaCrimson.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .size(38.dp)
                                .border(1.dp, if (added) DardaCrimson else Color.Transparent, CircleShape)
                                .clickable {
                                    selectedStickers = if (added) selectedStickers - em else (selectedStickers + em).take(6)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(em, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // Moroccan Music Picker (Lmorphine, Lferda, Stormy, Show, Inkonnu, etc.)
                Text(strings.storyMusicPickerTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(musicTracks, key = { it.id }) { track ->
                        val active = selectedTrack?.id == track.id && customAudioUrl.isBlank()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .border(1.dp, if (active) DardaCrimson else MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedTrack = track
                                    customAudioUrl = ""
                                    isPreviewing = false
                                    onStopPreview()
                                }
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(track.title, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                                Text(track.genre, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White.copy(alpha = 0.85f) else PremiumGold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = customAudioUrl,
                    onValueChange = {
                        customAudioUrl = it
                        if (it.isNotBlank()) selectedTrack = null
                    },
                    label = { Text(strings.storyCustomAudioUrlHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { audioPicker.launch("audio/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.storyPickAudio, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            if (isPreviewing) {
                                onStopPreview()
                                isPreviewing = false
                            } else {
                                val trk = selectedTrack ?: MusicTrackEntity("custom", "Custom", "", "Custom", customAudioUrl, 110, false)
                                onPreviewTrack(trk, customAudioUrl, clipStartSec.toInt())
                                isPreviewing = true
                            }
                        },
                        enabled = selectedTrack != null || customAudioUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPreviewing) strings.storyStopPreview else strings.storyPreviewAudio, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // 15-Second Clip Trim Slider
                Column {
                    val start = clipStartSec.toInt()
                    Text(
                        text = "${strings.storyTrimLabel}: ${start}s – ${start + 15}s",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFamily,
                        color = PremiumGold
                    )
                    Slider(
                        value = clipStartSec,
                        onValueChange = { clipStartSec = it },
                        valueRange = 0f..45f,
                        colors = SliderDefaults.colors(thumbColor = DardaCrimson, activeTrackColor = DardaCrimson)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onStopPreview()
                    onPostStory(
                        mediaType,
                        mediaUri,
                        textContent.trim(),
                        bgHex,
                        gradientEndHex,
                        fontStyle.key,
                        textColorHex,
                        selectedStickers.joinToString(","),
                        selectedTrack,
                        customAudioUrl.trim(),
                        clipStartSec.toInt()
                    )
                },
                enabled = textContent.isNotBlank() || mediaUri.isNotBlank() || selectedStickers.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson)
            ) {
                Text(strings.storyPostBtn, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onStopPreview()
                onDismiss()
            }) { Text(strings.cancel) }
        }
    )
}

@Composable
fun StoryViewerDialog(
    stories: List<StoryEntity>,
    initialIndex: Int,
    currentUserId: String,
    lowRamMode: Boolean,
    onDismiss: () -> Unit,
    onMarkViewed: (String) -> Unit,
    onPlayStoryAudio: (StoryEntity) -> Unit,
    onToggleMuteAudio: (Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onQuickEmojiReply: (StoryEntity, String) -> Unit,
    onDeleteStory: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0))) }
    var isMuted by remember { mutableStateOf(false) }
    var progress by remember(currentIndex) { mutableFloatStateOf(0f) }

    val story = stories.getOrNull(currentIndex)
    if (story == null) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }

    LaunchedEffect(story.id) {
        onMarkViewed(story.id)
        if (!isMuted && (story.musicGenre.isNotBlank() || story.musicCustomUri.isNotBlank())) {
            onPlayStoryAudio(story)
        } else {
            onStopAudio()
        }
    }

    // Auto-advance progress bar across 15s (or 6s visual preview in Low-RAM)
    LaunchedEffect(story.id, lowRamMode) {
        val totalMs = (story.clipDurationSec.coerceIn(5, 15) * 1000L)
        val tickMs = 100L
        var elapsed = 0L
        while (elapsed < totalMs) {
            delay(tickMs)
            elapsed += tickMs
            progress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
        }
        if (currentIndex < stories.lastIndex) {
            currentIndex++
        } else {
            onDismiss()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopAudio() }
    }

    Dialog(
        onDismissRequest = {
            onStopAudio()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val viewerBrush = if (story.gradientEndHex.isNotBlank()) {
            Brush.verticalGradient(listOf(parseHexColor(story.bgColorHex), parseHexColor(story.gradientEndHex)))
        } else {
            Brush.verticalGradient(listOf(parseHexColor(story.bgColorHex), parseHexColor(story.bgColorHex)))
        }
        val viewerFontStyle = StoryFontStyle.fromKey(story.fontStyle)
        val viewerStickers = story.stickersCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(viewerBrush)
                .pointerInput(currentIndex, stories.size, isRtl) {
                    detectTapGestures { offset ->
                        val tappedStart = offset.x < size.width / 2f
                        val goNext = if (isRtl) tappedStart else !tappedStart
                        if (goNext) {
                            if (currentIndex < stories.lastIndex) currentIndex++ else onDismiss()
                        } else {
                            if (currentIndex > 0) currentIndex--
                        }
                    }
                }
        ) {
            // Media layer
            when (story.mediaType) {
                "IMAGE" -> if (story.mediaUri.isNotBlank()) {
                    AsyncImage(
                        model = story.mediaUri,
                        contentDescription = story.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                "VIDEO" -> if (story.mediaUri.isNotBlank() && !lowRamMode) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(story.mediaUri))
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Text & Sticker overlay
            if (story.textContent.isNotBlank() || viewerStickers.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (story.textContent.isNotBlank()) {
                        Text(
                            text = story.textContent,
                            style = MaterialTheme.typography.headlineMedium,
                            color = parseHexColor(story.textColorHex.ifBlank { "#FFFFFF" }),
                            fontWeight = when (viewerFontStyle) {
                                StoryFontStyle.BOLD -> FontWeight.ExtraBold
                                StoryFontStyle.CLASSIC -> FontWeight.Medium
                                StoryFontStyle.NEON -> FontWeight.Bold
                                StoryFontStyle.TYPEWRITER -> FontWeight.Normal
                            },
                            fontFamily = when (viewerFontStyle) {
                                StoryFontStyle.CLASSIC -> FontFamily.Serif
                                StoryFontStyle.TYPEWRITER -> JetBrainsMonoFamily
                                else -> FontFamily.Default
                            },
                            textAlign = TextAlign.Center,
                            modifier = if (viewerFontStyle == StoryFontStyle.NEON) {
                                Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(1.5.dp, DardaCrimson, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            } else Modifier
                        )
                    }
                    if (viewerStickers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(text = viewerStickers.joinToString("  "), fontSize = 36.sp)
                    }
                }
            }

            // Top Scrim + Progress Bars + Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val fill = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> progress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { fill },
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserAvatar(displayName = story.displayName, colorHex = story.avatarColorHex, size = 36.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(story.displayName, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "@${story.username} · ${formatTime(story.createdAt)}",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    if (story.musicTitle.isNotBlank()) {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                onToggleMuteAudio(isMuted)
                                if (!isMuted) onPlayStoryAudio(story)
                            }
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = strings.muteMic,
                                tint = Color.White
                            )
                        }
                    }
                    if (story.userId == currentUserId) {
                        IconButton(onClick = {
                            onDeleteStory(story.id)
                            if (stories.size <= 1) onDismiss() else currentIndex = currentIndex.coerceAtMost(stories.lastIndex - 1).coerceAtLeast(0)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = Color.White)
                        }
                    }
                    IconButton(onClick = {
                        onStopAudio()
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = Color.White)
                    }
                }
                if (story.musicTitle.isNotBlank()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${story.musicTitle} · ${story.clipStartSec}s–${story.clipStartSec + story.clipDurationSec}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Bottom Quick Emoji Reply Row
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("🔥", "😂", "❤️", "🇲🇦", "👏").forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable { onQuickEmojiReply(story, emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
    }
}
