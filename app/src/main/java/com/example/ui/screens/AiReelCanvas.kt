package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReelEntity
import com.example.ui.components.parseHexColor
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun AiReelAnimatedPlayer(
    reel: ReelEntity,
    isCurrentPage: Boolean,
    isPaused: Boolean,
    lowRamMode: Boolean,
    onTogglePause: () -> Unit,
    onSceneChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = remember(reel.accentColorHex) { parseHexColor(reel.accentColorHex) }
    val secondary = remember(reel.secondaryColorHex) { parseHexColor(reel.secondaryColorHex) }
    val scenes = remember(reel.scriptLines, reel.title) {
        reel.scriptLines.split("|").map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { listOf(reel.title) }
    }
    val emojis = remember(reel.emojisCsv) {
        reel.emojisCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
            .ifEmpty { listOf("🔥", "⚡", "🎬") }
    }
    val durationSec = reel.durationSec.coerceIn(5, 30)

    var progress by remember(reel.id) { mutableFloatStateOf(0f) }
    var lastSceneIdx by remember(reel.id) { mutableStateOf(-1) }
    val activeSceneIdx = ((progress * scenes.size).toInt()).coerceIn(0, scenes.lastIndex)

    LaunchedEffect(reel.id, isCurrentPage, isPaused, lowRamMode) {
        if (!isCurrentPage || isPaused) return@LaunchedEffect
        val tickMs = if (lowRamMode) 120L else 40L
        val totalMs = durationSec * 1000L
        while (true) {
            delay(tickMs)
            val next = progress + (tickMs.toFloat() / totalMs)
            progress = if (next >= 1f) 0f else next
        }
    }

    LaunchedEffect(activeSceneIdx, isCurrentPage, isPaused, reel.id) {
        if (isCurrentPage && !isPaused && activeSceneIdx != lastSceneIdx) {
            lastSceneIdx = activeSceneIdx
            onSceneChanged(scenes[activeSceneIdx])
        }
    }

    val phase = progress * durationSec * 2.2f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.72f),
                        secondary,
                        Color(0xFF0A0A0D)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTogglePause
            )
    ) {
        // Lightweight procedural 9:16 animated Canvas tailored to each creator style
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.42f

            when (reel.animStyle % 6) {
                0 -> {
                    // MrBeast-style expanding prize rings & orbiting confetti sparks
                    for (r in 1..4) {
                        val radius = ((phase * 90f + r * 110f) % (w * 0.9f)) + 40f
                        drawCircle(
                            color = if (r % 2 == 0) PremiumGold.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }
                    val count = if (lowRamMode) 6 else 14
                    for (i in 0 until count) {
                        val angle = phase * 0.8f + (i * 2f * PI.toFloat() / count)
                        val dist = w * 0.30f + sin(phase * 1.5f + i) * 35f
                        drawCircle(
                            color = if (i % 3 == 0) PremiumGold else accent.copy(alpha = 0.9f),
                            radius = 6.dp.toPx(),
                            center = Offset(cx + cos(angle) * dist, cy + sin(angle) * dist)
                        )
                    }
                }
                1 -> {
                    // Speed-style high-energy radial speed lines
                    val lines = if (lowRamMode) 10 else 22
                    for (i in 0 until lines) {
                        val angle = (i * 2f * PI.toFloat() / lines) + phase * 0.6f
                        val innerR = 70f + ((phase * 140f + i * 25f) % 160f)
                        val outerR = innerR + 180f
                        drawLine(
                            color = if (i % 2 == 0) Color.White.copy(alpha = 0.28f) else accent.copy(alpha = 0.65f),
                            start = Offset(cx + cos(angle) * innerR, cy + sin(angle) * innerR),
                            end = Offset(cx + cos(angle) * outerR, cy + sin(angle) * outerR),
                            strokeWidth = if (i % 3 == 0) 5.dp.toPx() else 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
                2 -> {
                    // Bertub-style floating geometric comedy cards & pulses
                    val dots = if (lowRamMode) 5 else 10
                    for (i in 0 until dots) {
                        val x = ((i + 0.5f) / dots) * w
                        val y = (h * 0.2f) + ((phase * 110f + i * 130f) % (h * 0.6f))
                        drawCircle(
                            color = if (i % 2 == 0) Color.White.copy(alpha = 0.14f) else accent.copy(alpha = 0.35f),
                            radius = (18 + (i % 4) * 14).dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
                3, 4 -> {
                    // Audio waveform ribbons (Bilal Frayha / Raw Souelt)
                    val path = Path()
                    val steps = if (lowRamMode) 18 else 36
                    for (band in 0..2) {
                        path.reset()
                        val baseY = h * (0.34f + band * 0.08f)
                        for (s in 0..steps) {
                            val px = (s.toFloat() / steps) * w
                            val py = baseY + sin(s * 0.45f + phase * 3f + band * 1.4f) * (28f + band * 14f)
                            if (s == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        drawPath(
                            path = path,
                            color = if (band == 1) Color.White.copy(alpha = 0.55f) else accent.copy(alpha = 0.65f),
                            style = Stroke(width = (3 + band).dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                else -> {
                    // Moroccan memes animated diagonal zellige diamonds
                    val step = 130f
                    val offset = (phase * 40f) % step
                    var y = -step
                    while (y < h + step) {
                        var x = -step
                        while (x < w + step) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.09f),
                                radius = 26f,
                                center = Offset(x + offset, y + offset),
                                style = Stroke(width = 2.dp.toPx())
                            )
                            x += step
                        }
                        y += step
                    }
                }
            }
        }

        // Top playback progress bar
        LinearProgressIndicator(
            progress = { progress },
            color = Color.White,
            trackColor = Color.White.copy(alpha = 0.25f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(3.dp)
        )

        // Top HUD badge (AI REEL + duration + style counter)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = if (lowRamMode) "AI · ECO · ${durationSec}s" else "AI REEL · ${durationSec}s",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (reel.hudBadge.isNotBlank()) {
                Surface(
                    color = DardaCrimson,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = reel.hudBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFamily,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Center Kinetic Subtitle Stage + Animated Emoji Stickers
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            val activeEmoji = emojis[activeSceneIdx % emojis.size]
            val bounceDp = if (lowRamMode) 0.dp else (sin(phase * 3.5f) * 8f).dp
            Text(
                text = activeEmoji,
                fontSize = 64.sp,
                modifier = Modifier.padding(top = (bounceDp.coerceAtLeast(0.dp)))
            )

            Surface(
                color = Color.Black.copy(alpha = 0.56f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = scenes[activeSceneIdx],
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                scenes.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == activeSceneIdx) 22.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(if (idx == activeSceneIdx) DardaCrimson else Color.White.copy(alpha = 0.35f))
                    )
                }
            }

            if (isPaused) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}
