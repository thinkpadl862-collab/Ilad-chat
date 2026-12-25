package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MusicTrackEntity
import com.example.data.local.ReelEntity
import com.example.data.model.MusicGenres
import com.example.data.model.ReelCategories
import com.example.ui.components.PremiumBadgePill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold

@Composable
fun DeveloperMediaTab(
    reels: List<ReelEntity>,
    musicTracks: List<MusicTrackEntity>,
    onUpsertReel: (id: String?, title: String, creator: String, category: String, url: String, caption: String) -> Unit,
    onDeleteReel: (String) -> Unit,
    onUpsertTrack: (id: String?, title: String, artist: String, genre: String, audioUrl: String, bpm: Int) -> Unit,
    onDeleteTrack: (String) -> Unit,
    onPreviewTrack: (MusicTrackEntity) -> Unit,
    onStopPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    // Reel editor state
    var editingReelId by remember { mutableStateOf<String?>(null) }
    var reelTitle by remember { mutableStateOf("") }
    var reelCreator by remember { mutableStateOf("") }
    var reelCategory by remember { mutableStateOf(ReelCategories.BILAL_FRAYHA) }
    var reelUrl by remember { mutableStateOf("") }
    var reelCaption by remember { mutableStateOf("") }

    // Music track editor state
    var editingTrackId by remember { mutableStateOf<String?>(null) }
    var trackTitle by remember { mutableStateOf("") }
    var trackArtist by remember { mutableStateOf("") }
    var trackGenre by remember { mutableStateOf("Chaabi") }
    var trackUrl by remember { mutableStateOf("") }
    var trackBpm by remember { mutableStateOf("118") }
    var playingTrackId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { onStopPreview() }
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Reels Manager Form
        item(key = "reels_form") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = DardaCrimson)
                        Text(
                            text = if (editingReelId == null) strings.devReelsManagerTitle else "${strings.editProfile}: Reel",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        ReelCategories.creatorCategories.forEach { cat ->
                            val selected = reelCategory == cat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clickable {
                                        reelCategory = cat
                                        if (reelCreator.isBlank()) reelCreator = cat
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                    Text(cat, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = reelTitle, onValueChange = { reelTitle = it }, label = { Text(strings.reelsTitleLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reelCreator, onValueChange = { reelCreator = it }, label = { Text(strings.reelsCreatorLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reelUrl, onValueChange = { reelUrl = it }, label = { Text(strings.reelsUrlHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reelCaption, onValueChange = { reelCaption = it }, label = { Text(strings.reelsCaptionLabel) }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onUpsertReel(
                                    editingReelId,
                                    reelTitle.trim().ifEmpty { "$reelCategory Reel" },
                                    reelCreator.trim().ifEmpty { reelCategory },
                                    reelCategory,
                                    reelUrl.trim(),
                                    reelCaption.trim()
                                )
                                editingReelId = null
                                reelTitle = ""
                                reelCreator = ""
                                reelUrl = ""
                                reelCaption = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (editingReelId == null) strings.reelsAddBtn else strings.save, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Existing Reels List
        items(reels, key = { it.id }) { reel ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(reel.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            PremiumBadgePill(text = reel.category, isGold = false)
                        }
                        Text(
                            text = if (reel.videoUrl.isBlank()) "Sample Card" else reel.videoUrl,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = {
                        editingReelId = reel.id
                        reelTitle = reel.title
                        reelCreator = reel.creatorName
                        reelCategory = reel.category
                        reelUrl = reel.videoUrl
                        reelCaption = reel.caption
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.save, tint = PremiumGold, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDeleteReel(reel.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = DardaCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item(key = "divider_music") {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 4.dp))
        }

        // Moroccan Audio Tracks Manager Form
        item(key = "music_form") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = PremiumGold)
                        Text(strings.devMusicManagerTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(value = trackTitle, onValueChange = { trackTitle = it }, label = { Text(strings.devTrackTitleLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = trackArtist, onValueChange = { trackArtist = it }, label = { Text(strings.devTrackArtistLabel) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(
                            value = trackBpm,
                            onValueChange = { if (it.all { c -> c.isDigit() }) trackBpm = it },
                            label = { Text("BPM") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(88.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        MusicGenres.take(4).forEach { g ->
                            val selected = trackGenre == g
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) PremiumGold else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clickable { trackGenre = g }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(g.replace("Moroccan ", ""), style = MaterialTheme.typography.labelSmall, color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface, maxLines = 1)
                                }
                            }
                        }
                    }
                    OutlinedTextField(value = trackUrl, onValueChange = { trackUrl = it }, label = { Text(strings.storyCustomAudioUrlHint) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (trackTitle.isNotBlank()) {
                                onUpsertTrack(
                                    editingTrackId,
                                    trackTitle.trim(),
                                    trackArtist.trim().ifEmpty { "Moroccan Preset" },
                                    trackGenre,
                                    trackUrl.trim(),
                                    trackBpm.toIntOrNull()?.coerceIn(70, 160) ?: 112
                                )
                                editingTrackId = null
                                trackTitle = ""
                                trackArtist = ""
                                trackUrl = ""
                            }
                        },
                        enabled = trackTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = PremiumGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Text(if (editingTrackId == null) strings.devAddTrackBtn else strings.save, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Existing Music Tracks List
        items(musicTracks, key = { it.id }) { track ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = {
                        if (playingTrackId == track.id) {
                            onStopPreview()
                            playingTrackId = null
                        } else {
                            onPreviewTrack(track)
                            playingTrackId = track.id
                        }
                    }) {
                        Icon(
                            imageVector = if (playingTrackId == track.id) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (playingTrackId == track.id) DardaCrimson else PremiumGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${track.genre} · ${track.artist} · ${track.bpm} BPM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        editingTrackId = track.id
                        trackTitle = track.title
                        trackArtist = track.artist
                        trackGenre = track.genre
                        trackUrl = track.audioUrl
                        trackBpm = track.bpm.toString()
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = strings.save, tint = PremiumGold, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDeleteTrack(track.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = DardaCrimson, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
