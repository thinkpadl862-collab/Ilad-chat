package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DirectMessageEntity
import com.example.data.local.MusicTrackEntity
import com.example.data.local.UserEntity
import com.example.data.local.UserNoteEntity
import com.example.data.model.DEV_ACCOUNT_ID
import com.example.data.model.StoryStickerPalette
import com.example.data.model.UserStatus
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTime
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.PremiumGold

@Composable
fun MessagesScreen(
    currentUser: UserEntity,
    allUsers: List<UserEntity>,
    notes: List<UserNoteEntity>,
    musicTracks: List<MusicTrackEntity>,
    directMessages: List<DirectMessageEntity>,
    lowRamMode: Boolean,
    onPostNote: (text: String, emoji: String, track: MusicTrackEntity?) -> Unit,
    onDeleteNote: (String) -> Unit,
    onPreviewTrack: (MusicTrackEntity) -> Unit,
    onStopAudio: () -> Unit,
    onSendDirectMessage: (peerId: String, content: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var activePeer by remember { mutableStateOf<UserEntity?>(null) }
    var showCreateNoteDialog by remember { mutableStateOf(false) }
    var viewingNote by remember { mutableStateOf<UserNoteEntity?>(null) }

    val devUser = remember(allUsers) {
        allUsers.firstOrNull { it.id == DEV_ACCOUNT_ID }
            ?: UserEntity(
                id = DEV_ACCOUNT_ID,
                username = "imad_dev",
                displayName = "عماد - المطور (Imad)",
                passwordHash = "",
                avatarColorHex = "#E5253A",
                status = UserStatus.ONLINE.key,
                bio = "Official Imad Chat Developer",
                customBadge = "DEV",
                isVerified = true,
                followersCountDisplay = "20M"
            )
    }

    val otherUsers = remember(allUsers, currentUser.id) {
        allUsers.filter { it.id != currentUser.id && it.id != DEV_ACCOUNT_ID }
    }

    if (activePeer != null) {
        val peer = activePeer!!
        BackHandler { activePeer = null }
        DirectMessageThreadView(
            peer = peer,
            currentUser = currentUser,
            messages = directMessages.filter { it.peerId == peer.id },
            lowRamMode = lowRamMode,
            onBack = { activePeer = null },
            onSend = { text -> onSendDirectMessage(peer.id, text) },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Horizontal Instagram-style 24-Hour Notes Bar with Moroccan Music
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                Text(
                    text = if (strings.isArabic) "ملاحظات 24 ساعة (Notes)" else "24h Notes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Add / Post Note slot
                    item(key = "add_note") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(78.dp)
                                .testTag("add_note_button")
                                .clickable { showCreateNoteDialog = true }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = if (strings.isArabic) "شارك Note..." else "Share note...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(contentAlignment = Alignment.BottomEnd) {
                                UserAvatar(
                                    displayName = currentUser.displayName,
                                    colorHex = currentUser.avatarColorHex,
                                    avatarUrl = currentUser.avatarUrl,
                                    size = 54.dp,
                                    lowRamMode = lowRamMode
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(DardaCrimson)
                                        .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (strings.isArabic) "ملاحظتك" else "Your Note",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    items(notes, key = { it.id }) { note ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(84.dp)
                                .clickable {
                                    viewingNote = note
                                    val trk = musicTracks.firstOrNull { it.id == note.musicTrackId }
                                        ?: musicTracks.firstOrNull { it.title.equals(note.musicTitle, ignoreCase = true) }
                                    if (trk != null) onPreviewTrack(trk)
                                }
                        ) {
                            // Speech bubble above avatar
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        if (note.userId == DEV_ACCOUNT_ID) DardaCrimson else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${note.emoji} ${note.text}".trim(),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    if (note.musicTitle.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(10.dp))
                                            Text(
                                                text = note.musicTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                color = DardaCrimson,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (note.userId == DEV_ACCOUNT_ID) DardaCrimson else Color.White.copy(alpha = 0.7f), CircleShape)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    displayName = note.displayName,
                                    colorHex = note.avatarColorHex,
                                    size = 50.dp,
                                    lowRamMode = lowRamMode
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = note.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // PINNED OFFICIAL DEVELOPER ACCOUNT AT TOP
            item(key = "pinned_dev_imad") {
                val lastDevMsg = directMessages.lastOrNull { it.peerId == DEV_ACCOUNT_ID }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DardaCrimson.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, DardaCrimson, RoundedCornerShape(16.dp))
                        .testTag("pinned_dev_chat_card")
                        .clickable { activePeer = devUser }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatar(
                            displayName = "Imad",
                            colorHex = "#E5253A",
                            size = 50.dp,
                            status = UserStatus.ONLINE,
                            lowRamMode = lowRamMode
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "عماد - المطور (Imad)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Rounded.Verified, contentDescription = "Verified Developer", tint = DardaCrimson, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = lastDevMsg?.content
                                    ?: if (strings.isArabic) "تواصل مباشر مع المطور أو التبليغ عن مخالفة" else "Chat directly with the developer or report a user",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        PremiumBadgePill(text = "DEV", isGold = false)
                    }
                }
            }

            item(key = "dm_header") {
                Text(
                    text = if (strings.isArabic) "الرسائل المباشرة" else "Direct Messages",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(otherUsers, key = { it.id }) { peer ->
                val lastMsg = directMessages.lastOrNull { it.peerId == peer.id }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                        .clickable { activePeer = peer }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UserAvatar(
                            displayName = peer.displayName,
                            colorHex = peer.avatarColorHex,
                            avatarUrl = peer.avatarUrl,
                            size = 46.dp,
                            status = UserStatus.fromKey(peer.status),
                            lowRamMode = lowRamMode
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(peer.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (peer.isVerified) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(15.dp))
                                }
                                if (peer.hasActivePremium) {
                                    PremiumBadgePill(text = peer.customBadge, isGold = true)
                                }
                            }
                            Text(
                                text = lastMsg?.content ?: "@${peer.username} · ${peer.bio}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (lastMsg != null) {
                            Text(
                                text = formatTime(lastMsg.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateNoteDialog) {
        CreateNoteDialog(
            musicTracks = musicTracks,
            onDismiss = {
                onStopAudio()
                showCreateNoteDialog = false
            },
            onPreviewTrack = onPreviewTrack,
            onStopAudio = onStopAudio,
            onPost = { text, emoji, track ->
                onPostNote(text, emoji, track)
                onStopAudio()
                showCreateNoteDialog = false
            }
        )
    }

    viewingNote?.let { note ->
        DisposableEffect(note.id) {
            onDispose { onStopAudio() }
        }
        AlertDialog(
            onDismissRequest = {
                onStopAudio()
                viewingNote = null
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(note.displayName, fontWeight = FontWeight.Bold)
                    if (note.userId == DEV_ACCOUNT_ID) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (note.emoji.isNotBlank()) {
                        Text(note.emoji, fontSize = 44.sp)
                    }
                    Text(
                        text = note.text,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (note.musicTitle.isNotBlank()) {
                        Surface(
                            color = DardaCrimson.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(18.dp))
                                Text("${note.musicTitle} · ${note.musicGenre}", fontWeight = FontWeight.Bold)
                                IconButton(onClick = onStopAudio) {
                                    Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = DardaCrimson)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onStopAudio()
                    viewingNote = null
                }) {
                    Text(strings.close)
                }
            },
            dismissButton = {
                if (note.userId == currentUser.id) {
                    TextButton(onClick = {
                        onDeleteNote(note.id)
                        onStopAudio()
                        viewingNote = null
                    }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.delete, color = DardaCrimson)
                    }
                }
            }
        )
    }
}

@Composable
private fun DirectMessageThreadView(
    peer: UserEntity,
    currentUser: UserEntity,
    messages: List<DirectMessageEntity>,
    lowRamMode: Boolean,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var draft by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dm_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                }
                UserAvatar(
                    displayName = peer.displayName,
                    colorHex = peer.avatarColorHex,
                    avatarUrl = peer.avatarUrl,
                    size = 40.dp,
                    status = UserStatus.fromKey(peer.status),
                    lowRamMode = lowRamMode
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(peer.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (peer.isVerified) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text("@${peer.username}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Text(
                        text = if (strings.isArabic) "ابدأ المحادثة دابا مع ${peer.displayName}" else "Start chatting with ${peer.displayName}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == currentUser.id
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isMine) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = msg.content,
                                color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = formatTime(msg.timestamp),
                                color = if (isMine) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (strings.isArabic) "كتب رسالة لـ ${peer.displayName}..." else "Message ${peer.displayName}...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).testTag("dm_input")
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank(),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (draft.isNotBlank()) DardaCrimson else MaterialTheme.colorScheme.surfaceContainerHigh)
                        .testTag("dm_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.send, tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun CreateNoteDialog(
    musicTracks: List<MusicTrackEntity>,
    onDismiss: () -> Unit,
    onPreviewTrack: (MusicTrackEntity) -> Unit,
    onStopAudio: () -> Unit,
    onPost: (text: String, emoji: String, track: MusicTrackEntity?) -> Unit
) {
    val strings = LocalAppStrings.current
    var text by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🔥") }
    var selectedTrack by remember { mutableStateOf<MusicTrackEntity?>(musicTracks.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (strings.isArabic) "ملاحظة جديدة (24 ساعة)" else "New 24h Note", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 60) text = it },
                    label = { Text(if (strings.isArabic) "كتب ملاحظتك..." else "Write your note...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_text_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StoryStickerPalette.forEach { em ->
                        val selected = selectedEmoji == em
                        Surface(
                            shape = CircleShape,
                            color = if (selected) DardaCrimson.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .size(40.dp)
                                .border(1.dp, if (selected) DardaCrimson else Color.Transparent, CircleShape)
                                .clickable { selectedEmoji = em }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(em, fontSize = 18.sp)
                            }
                        }
                    }
                }
                Text(
                    text = if (strings.isArabic) "موسيقى مغربية (Stormy, Lmorphine, Lferda, Show, Inkonnu...)" else "Moroccan Music Preset",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    musicTracks.forEach { trk ->
                        val selected = selectedTrack?.id == trk.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .height(38.dp)
                                .clickable {
                                    selectedTrack = if (selected) null else trk
                                    if (!selected) onPreviewTrack(trk) else onStopAudio()
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = if (selected) Color.White else DardaCrimson, modifier = Modifier.size(14.dp))
                                Text(
                                    text = trk.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPost(text.trim(), selectedEmoji, selectedTrack) },
                enabled = text.isNotBlank() || selectedEmoji.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                modifier = Modifier.testTag("post_note_confirm")
            ) {
                Text(if (strings.isArabic) "نشر Note" else "Post Note", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
