package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.SpeakerPhone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChannelEntity
import com.example.data.local.UserEntity
import com.example.data.model.AudioOutputDevice
import com.example.data.model.VoiceRoomParticipant
import com.example.ui.VoiceRoomState
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.StatusOnline

@Composable
fun VoiceRoomContent(
    channel: ChannelEntity,
    participants: List<VoiceRoomParticipant>,
    currentUser: UserEntity,
    voiceState: VoiceRoomState,
    micLevel: Float,
    lowRamMode: Boolean,
    onMicPermissionResult: (Boolean) -> Unit,
    onJoinVoice: () -> Unit,
    onDisconnectVoice: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onRefreshDevices: () -> Unit,
    onSelectDevice: (AudioOutputDevice) -> Unit,
    onToggleHdAudio: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onOpenPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val isConnectedHere = voiceState.connectedChannelId == channel.id
    var showDevicePicker by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onMicPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        onMicPermissionResult(granted)
    }

    val previewBg = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_voice_bg_1798222489127)
    } else {
        null
    }

    val smoothedLevel = if (lowRamMode) {
        micLevel
    } else {
        animateFloatAsState(targetValue = micLevel, label = "mic_level").value
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (!lowRamMode) {
            AsyncImage(
                model = R.drawable.img_voice_bg_1798222489127,
                contentDescription = null,
                placeholder = previewBg,
                error = previewBg,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.80f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Voice Room Header Card
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isConnectedHere) StatusOnline.copy(alpha = 0.18f) else DardaCrimson.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isConnectedHere) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isConnectedHere) StatusOnline else DardaCrimson,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isConnectedHere) strings.connected else strings.notConnected,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isConnectedHere) StatusOnline else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (voiceState.isHdAudio && currentUser.hasActivePremium) {
                            PremiumGold.copy(alpha = 0.18f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ) {
                        Text(
                            text = if (voiceState.isHdAudio && currentUser.hasActivePremium) "192 kbps HD" else "${channel.bitrateKbps} kbps",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = if (voiceState.isHdAudio && currentUser.hasActivePremium) PremiumGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Mic Permission Card if missing
            if (!voiceState.hasMicPermission && isConnectedHere) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.MicOff, contentDescription = null, tint = DardaCrimson)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.micPermissionTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(strings.micPermissionDesc, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson)
                        ) {
                            Text(strings.grantMic, color = Color.White)
                        }
                    }
                }
            }

            // Screen share active indicator (Premium 1080p)
            if (isConnectedHere && voiceState.isScreenSharing1080p) {
                Surface(
                    color = DardaCrimson.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DardaCrimson.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.PresentToAll, contentDescription = null, tint = DardaCrimson)
                        Text(
                            text = strings.screenShareActive,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        PremiumBadgePill(text = "1080p", isGold = true)
                    }
                }
            }

            // Participants Grid with active speaker rings
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(participants, key = { it.id }) { p ->
                    ParticipantCard(
                        participant = p,
                        lowRamMode = lowRamMode
                    )
                }
            }

            // Live Mic Input Meter when connected & unmuted
            if (isConnectedHere && voiceState.hasMicPermission && !voiceState.isMuted && !voiceState.isDeafened) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = StatusOnline, modifier = Modifier.size(18.dp))
                        LinearProgressIndicator(
                            progress = { smoothedLevel },
                            color = if (smoothedLevel > 0.14f) StatusOnline else DardaCrimson,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = "${(smoothedLevel * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily
                        )
                    }
                }
            }

            // Quality & Screen Share Feature Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureToggleChip(
                    icon = Icons.Rounded.HighQuality,
                    label = if (voiceState.isHdAudio && currentUser.hasActivePremium) "HD 192k" else "64k Std",
                    isActive = voiceState.isHdAudio && currentUser.hasActivePremium,
                    isLocked = !currentUser.hasActivePremium,
                    onClick = onToggleHdAudio,
                    modifier = Modifier.weight(1f)
                )
                FeatureToggleChip(
                    icon = Icons.Rounded.PresentToAll,
                    label = strings.screenShare1080p,
                    isActive = voiceState.isScreenSharing1080p,
                    isLocked = !currentUser.hasActivePremium,
                    onClick = {
                        if (!currentUser.hasActivePremium) onOpenPremium() else onToggleScreenShare()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Primary Controls Bar
            if (!isConnectedHere) {
                Button(
                    onClick = {
                        if (!voiceState.hasMicPermission) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                        onJoinVoice()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOnline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("join_voice_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.joinVoice,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VoiceCircleButton(
                            icon = if (voiceState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            label = if (voiceState.isMuted) strings.unmuteMic else strings.muteMic,
                            containerColor = if (voiceState.isMuted) DardaCrimson else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = Color.White,
                            testTag = "voice_mute_button",
                            onClick = onToggleMute
                        )
                        VoiceCircleButton(
                            icon = if (voiceState.isDeafened) Icons.Rounded.HeadsetOff else Icons.Rounded.Headset,
                            label = if (voiceState.isDeafened) strings.undeafen else strings.deafen,
                            containerColor = if (voiceState.isDeafened) DardaCrimson else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = Color.White,
                            testTag = "voice_deafen_button",
                            onClick = onToggleDeafen
                        )
                        VoiceCircleButton(
                            icon = when {
                                voiceState.selectedDevice?.isBluetooth == true -> Icons.Rounded.BluetoothAudio
                                voiceState.selectedDevice?.isSpeaker == true -> Icons.Rounded.SpeakerPhone
                                else -> Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            label = strings.audioDevice,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            testTag = "voice_device_button",
                            onClick = {
                                onRefreshDevices()
                                showDevicePicker = true
                            }
                        )
                        VoiceCircleButton(
                            icon = Icons.Rounded.CallEnd,
                            label = strings.leaveVoice,
                            containerColor = DardaCrimson,
                            contentColor = Color.White,
                            testTag = "voice_disconnect_button",
                            onClick = onDisconnectVoice
                        )
                    }
                }
            }
        }
    }

    if (showDevicePicker) {
        AlertDialog(
            onDismissRequest = { showDevicePicker = false },
            title = { Text(strings.audioDevice) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    voiceState.availableDevices.forEach { device ->
                        val isSelected = device.id == voiceState.selectedDevice?.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectDevice(device)
                                    showDevicePicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        device.isBluetooth -> Icons.Rounded.BluetoothAudio
                                        device.isSpeaker -> Icons.Rounded.SpeakerPhone
                                        else -> Icons.Rounded.Headset
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) DardaCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(device.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (strings.isArabic) device.typeLabelAr else device.typeLabelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = DardaCrimson)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDevicePicker = false }) { Text(strings.close) }
            }
        )
    }
}

@Composable
private fun ParticipantCard(
    participant: VoiceRoomParticipant,
    lowRamMode: Boolean
) {
    val strings = LocalAppStrings.current
    val ringColor = if (participant.isSpeaking) StatusOnline else MaterialTheme.colorScheme.outline
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (participant.isSpeaking) 2.5.dp else 1.dp,
                color = ringColor,
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                UserAvatar(
                    displayName = participant.displayName,
                    colorHex = participant.avatarColorHex,
                    size = 64.dp,
                    lowRamMode = lowRamMode
                )
                if (participant.isMuted || participant.isDeafened) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(DardaCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (participant.isDeafened) Icons.AutoMirrored.Rounded.VolumeOff else Icons.Rounded.MicOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = participant.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (participant.badge.isNotBlank()) {
                    PremiumBadgePill(text = participant.badge, isGold = true)
                }
            }
            Text(
                text = when {
                    participant.isSpeaking -> strings.speakingNow
                    participant.isDeafened -> strings.deafen
                    participant.isMuted -> strings.muteMic
                    else -> "@${participant.username}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (participant.isSpeaking) StatusOnline else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VoiceCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(containerColor)
                .testTag(testTag)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun FeatureToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isActive: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) DardaCrimson.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
        modifier = modifier
            .height(48.dp)
            .border(
                1.dp,
                if (isActive) DardaCrimson else MaterialTheme.colorScheme.outline,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isLocked) Icons.Rounded.Lock else icon,
                contentDescription = null,
                tint = if (isActive) DardaCrimson else if (isLocked) PremiumGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
