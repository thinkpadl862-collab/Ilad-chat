package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelEntity
import com.example.data.local.ServerEntity
import com.example.data.local.UserEntity
import com.example.data.model.AvatarColorPalette
import com.example.data.model.ChannelType
import com.example.data.model.UserStatus
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.parseHexColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.StatusOnline

@Composable
fun ServerChannelPanel(
    joinedServers: List<ServerEntity>,
    allServers: List<ServerEntity>,
    selectedServer: ServerEntity?,
    channels: List<ChannelEntity>,
    selectedChannelId: String?,
    connectedVoiceChannelId: String?,
    currentUser: UserEntity,
    lowRamMode: Boolean,
    onSelectServer: (String) -> Unit,
    onSelectChannel: (String) -> Unit,
    onCreateServer: (String, String, String) -> Unit,
    onJoinServer: (String) -> Unit,
    onJoinByCode: (String) -> Unit,
    onCreateChannel: (String, ChannelType, String, Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showCreateServer by remember { mutableStateOf(false) }
    var showJoinServer by remember { mutableStateOf(false) }
    var showCreateChannel by remember { mutableStateOf(false) }

    val textChannels = channels.filter { it.type == ChannelType.TEXT.key }
    val voiceChannels = channels.filter { it.type == ChannelType.VOICE.key }

    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Left narrow Server Icon Rail (Discord style)
        Column(
            modifier = Modifier
                .width(68.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // App emblem mark
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DardaCrimson),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = strings.appName,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            HorizontalDivider(
                modifier = Modifier.width(32.dp),
                color = MaterialTheme.colorScheme.outline
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(joinedServers, key = { it.id }) { srv ->
                    val isSelected = srv.id == selectedServer?.id
                    val accent = parseHexColor(srv.accentColorHex)
                    val textColor = if (accent.luminance() > 0.6f) Color(0xFF141418) else Color.White
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(if (isSelected) RoundedCornerShape(14.dp) else CircleShape)
                            .background(if (isSelected) accent else MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("server_icon_${srv.id}")
                            .clickable { onSelectServer(srv.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = srv.shortCode,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) textColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                item {
                    IconButton(
                        onClick = { showCreateServer = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .testTag("create_server_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.createServer,
                            tint = StatusOnline,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                item {
                    IconButton(
                        onClick = { showJoinServer = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .testTag("join_server_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = strings.joinServer,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Right Channel List Panel
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Server Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = selectedServer?.name ?: strings.servers,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showCreateChannel = true },
                        modifier = Modifier.testTag("create_channel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.createChannel,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                selectedServer?.let { srv ->
                    Text(
                        text = "${srv.inviteCode}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = DardaCrimson
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Channels Scrollable List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    SectionHeader(text = strings.textChannels)
                }
                items(textChannels, key = { it.id }) { ch ->
                    ChannelRow(
                        channel = ch,
                        isSelected = ch.id == selectedChannelId,
                        isVoiceConnected = false,
                        onClick = { onSelectChannel(ch.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    SectionHeader(text = strings.voiceRooms)
                }
                items(voiceChannels, key = { it.id }) { ch ->
                    ChannelRow(
                        channel = ch,
                        isSelected = ch.id == selectedChannelId,
                        isVoiceConnected = ch.id == connectedVoiceChannelId,
                        onClick = { onSelectChannel(ch.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    // Subtle Premium Promo Card in sidebar
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DardaCrimson.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .testTag("sidebar_premium_card")
                            .clickable { onOpenPremium() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.premiumTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "20 DH · 30 DH · 200 DH",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = PremiumGold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom User Strip
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("sidebar_profile_button")
                        .clickable { onOpenProfile() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserAvatar(
                        displayName = currentUser.displayName,
                        colorHex = currentUser.avatarColorHex,
                        avatarUrl = currentUser.avatarUrl,
                        size = 36.dp,
                        status = UserStatus.fromKey(currentUser.status),
                        lowRamMode = lowRamMode
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentUser.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentUser.hasActivePremium) {
                                PremiumBadgePill(text = currentUser.customBadge, isGold = true)
                            }
                        }
                        Text(
                            text = "@${currentUser.username}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("sidebar_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = strings.settings,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showCreateServer) {
        CreateServerDialog(
            onDismiss = { showCreateServer = false },
            onCreate = { name, color, desc ->
                onCreateServer(name, color, desc)
                showCreateServer = false
            }
        )
    }

    if (showJoinServer) {
        JoinServerDialog(
            allServers = allServers,
            onDismiss = { showJoinServer = false },
            onJoinServer = { id ->
                onJoinServer(id)
                showJoinServer = false
            },
            onJoinByCode = { code ->
                onJoinByCode(code)
                showJoinServer = false
            }
        )
    }

    if (showCreateChannel) {
        CreateChannelDialog(
            hasPremium = currentUser.hasActivePremium,
            onDismiss = { showCreateChannel = false },
            onCreate = { name, type, topic, isHd ->
                onCreateChannel(name, type, topic, isHd)
                showCreateChannel = false
            }
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
private fun ChannelRow(
    channel: ChannelEntity,
    isSelected: Boolean,
    isVoiceConnected: Boolean,
    onClick: () -> Unit
) {
    val isVoice = channel.type == ChannelType.VOICE.key
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val iconColor = when {
        isVoiceConnected -> StatusOnline
        isSelected -> DardaCrimson
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .testTag("channel_row_${channel.id}")
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isVoice) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Tag,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = channel.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isVoice && channel.bitrateKbps >= 192) {
            PremiumBadgePill(text = "HD", isGold = true)
        }
        if (isVoiceConnected) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(StatusOnline)
            )
        }
    }
}

@Composable
private fun CreateServerDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var colorHex by remember { mutableStateOf(AvatarColorPalette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createServer) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.serverName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(strings.serverDesc) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AvatarColorPalette.take(6).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    if (colorHex == hex) 3.dp else 1.dp,
                                    if (colorHex == hex) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.outline,
                                    CircleShape
                                )
                                .clickable { colorHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, colorHex, desc) },
                enabled = name.isNotBlank(),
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

@Composable
private fun JoinServerDialog(
    allServers: List<ServerEntity>,
    onDismiss: () -> Unit,
    onJoinServer: (String) -> Unit,
    onJoinByCode: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var code by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.joinServer) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text(strings.inviteCode) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onJoinByCode(code) },
                        enabled = code.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson)
                    ) {
                        Text(strings.join, color = Color.White)
                    }
                }
                HorizontalDivider()
                Text(
                    text = strings.discoverServers,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                allServers.forEach { srv ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(parseHexColor(srv.accentColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(srv.shortCode, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(srv.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text(
                                    srv.inviteCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = DardaCrimson
                                )
                            }
                            TextButton(
                                onClick = { onJoinServer(srv.id) },
                                enabled = !srv.isJoined
                            ) {
                                Text(if (srv.isJoined) strings.joined else strings.join)
                            }
                        }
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
private fun CreateChannelDialog(
    hasPremium: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, ChannelType, String, Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ChannelType.TEXT) }
    var hdAudio by remember { mutableStateOf(hasPremium) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.createChannel) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ChannelType.TEXT to strings.channelTypeText, ChannelType.VOICE to strings.channelTypeVoice)
                        .forEach { (type, label) ->
                            val selected = selectedType == type
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { selectedType = type }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.channelName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text(strings.channelTopic) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selectedType == ChannelType.VOICE) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hdAudio && hasPremium,
                            onCheckedChange = { if (hasPremium) hdAudio = it },
                            enabled = hasPremium
                        )
                        Text(
                            text = if (hasPremium) strings.hdQuality else "${strings.hdQuality} (${strings.premiumRequired})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedType, topic, hdAudio) },
                enabled = name.isNotBlank(),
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
