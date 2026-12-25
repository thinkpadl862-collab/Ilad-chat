package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ChannelEntity
import com.example.data.local.MessageEntity
import com.example.data.local.UserEntity
import com.example.ui.PendingAttachment
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatTime
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.WarningAmber

@Composable
fun ChatRoomContent(
    channel: ChannelEntity,
    messages: List<MessageEntity>,
    currentUser: UserEntity,
    isOnline: Boolean,
    queuedCount: Int,
    lowRamMode: Boolean,
    pendingAttachment: PendingAttachment?,
    onSendMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onPickAttachment: (Uri) -> Unit,
    onClearAttachment: () -> Unit,
    onReconnectAndFlush: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickAttachment(uri)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            if (lowRamMode) {
                listState.scrollToItem(messages.lastIndex)
            } else {
                listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Offline / Queue status banner
        if (!isOnline || queuedCount > 0) {
            Surface(
                color = WarningAmber.copy(alpha = 0.16f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (!isOnline) Icons.Rounded.CloudOff else Icons.Rounded.Sync,
                        contentDescription = null,
                        tint = WarningAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (queuedCount > 0) {
                            "${strings.queuedBannerTitle}: $queuedCount"
                        } else {
                            if (currentUser.hasActivePremium) strings.offlineMessageHint else strings.offlineFreeLocked
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isOnline && currentUser.hasActivePremium) {
                        TextButton(onClick = onReconnectAndFlush) {
                            Text(strings.flushNow, color = WarningAmber, fontWeight = FontWeight.Bold)
                        }
                    } else if (!isOnline && !currentUser.hasActivePremium) {
                        TextButton(onClick = onOpenPremium) {
                            Text(strings.viewPlans, color = DardaCrimson, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Channel welcome card
            item(key = "welcome_${channel.id}") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tag,
                            contentDescription = null,
                            tint = DardaCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "#${channel.name}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (channel.topic.isNotBlank()) {
                        Text(
                            text = channel.topic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (currentUser.hasActivePremium) strings.fileLimitPremium else strings.fileLimitFree,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (currentUser.hasActivePremium) DardaCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.noMessagesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                MessageItemRow(
                    message = msg,
                    isOwnMessage = msg.senderId == currentUser.id,
                    lowRamMode = lowRamMode,
                    onDelete = { onDeleteMessage(msg.id) }
                )
            }
        }

        // Pending Attachment preview strip
        if (pendingAttachment != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = DardaCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${pendingAttachment.label} · ${"%.1f".format(pendingAttachment.sizeMb)} MB",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onClearAttachment) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.close, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Composer Input Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val canComposeOffline = isOnline || currentUser.hasActivePremium
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = canComposeOffline,
                    modifier = Modifier.testTag("attach_media_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = strings.attachMedia,
                        tint = if (canComposeOffline) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline
                    )
                }

                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            text = when {
                                !isOnline && currentUser.hasActivePremium -> strings.offlineMessageHint
                                !isOnline -> strings.offlineFreeLocked
                                else -> "${strings.messageHint} #${channel.name}"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    enabled = canComposeOffline,
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DardaCrimson,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input")
                )

                Button(
                    onClick = {
                        if (!canComposeOffline) {
                            onOpenPremium()
                        } else {
                            onSendMessage(draft)
                            draft = ""
                        }
                    },
                    enabled = if (canComposeOffline) (draft.isNotBlank() || pendingAttachment != null) else true,
                    contentPadding = PaddingValues(0.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isOnline && currentUser.hasActivePremium) WarningAmber else DardaCrimson
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_message_button")
                ) {
                    Icon(
                        imageVector = when {
                            !canComposeOffline -> Icons.Rounded.Lock
                            !isOnline -> Icons.Rounded.Schedule
                            else -> Icons.AutoMirrored.Rounded.Send
                        },
                        contentDescription = strings.send,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageItemRow(
    message: MessageEntity,
    isOwnMessage: Boolean,
    lowRamMode: Boolean,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    var manuallyLoadedMedia by remember(message.id) { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (message.isQueuedOffline) {
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(WarningAmber.copy(alpha = 0.08f))
                        .border(1.dp, WarningAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(8.dp)
                } else {
                    Modifier
                }
            ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        UserAvatar(
            displayName = message.senderName,
            colorHex = message.senderAvatarColor,
            avatarUrl = message.senderAvatarUrl,
            size = 38.dp,
            lowRamMode = lowRamMode
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isOwnMessage) DardaCrimson else MaterialTheme.colorScheme.onBackground
                )
                if (message.senderBadge.isNotBlank()) {
                    PremiumBadgePill(text = message.senderBadge, isGold = true)
                }
                Text(
                    text = formatTime(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (message.isQueuedOffline) {
                    Surface(
                        color = WarningAmber.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = strings.queuedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (message.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (message.attachmentLabel.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                if (lowRamMode && !manuallyLoadedMedia && message.attachmentUri.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { manuallyLoadedMedia = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.lowRamMediaHidden,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${message.attachmentLabel} · ${"%.1f".format(message.attachmentSizeMb)} MB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = strings.tapToLoad,
                                style = MaterialTheme.typography.labelMedium,
                                color = DardaCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        Column {
                            if (message.attachmentUri.isNotBlank()) {
                                AsyncImage(
                                    model = message.attachmentUri,
                                    contentDescription = message.attachmentLabel,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                )
                            }
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${message.attachmentLabel} · ${"%.1f".format(message.attachmentSizeMb)} MB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isOwnMessage) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
