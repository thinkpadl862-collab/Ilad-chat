package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ReelCategories
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.PremiumGold

@Composable
fun AiReelGeneratorDialog(
    isGenerating: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onGenerate: (topic: String, style: String, durationSec: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var topic by remember { mutableStateOf("") }
    var style by remember { mutableStateOf(ReelCategories.MRBEAST_AI) }
    var durationSec by remember { mutableIntStateOf(10) }

    AlertDialog(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PremiumGold)
                Text(
                    text = if (strings.isArabic) "توليد Reel بالذكاء الاصطناعي" else "Generate AI Reel",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text(if (strings.isArabic) "الموضوع (أي فكرة بغيتي)" else "Topic (any idea)") },
                    placeholder = {
                        Text(if (strings.isArabic) "مثلاً: تحدي أتاي فـ مراكش..." else "e.g. Moroccan street challenge...")
                    },
                    maxLines = 2,
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_reel_topic_input")
                )

                Text(
                    text = if (strings.isArabic) "الستايل" else "Style",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReelCategories.creatorCategories.forEach { cat ->
                        val selected = style == cat
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .height(40.dp)
                                .clickable(enabled = !isGenerating) { style = cat }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (strings.isArabic) "المدة" else "Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf(10, 20, 30).forEach { sec ->
                        val selected = durationSec == sec
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) PremiumGold else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clickable(enabled = !isGenerating) { durationSec = sec }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${sec}s",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = DardaCrimson,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (isGenerating) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = DardaCrimson,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = if (strings.isArabic) "كنصايبو ليك السكريبت والأنيميشن..." else "Generating AI script & animation...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onGenerate(topic.trim(), style, durationSec) },
                enabled = topic.isNotBlank() && !isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                modifier = Modifier.testTag("ai_reel_generate_confirm")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (strings.isArabic) "توليد الآن" else "Generate", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isGenerating) {
                Text(strings.cancel)
            }
        }
    )
}
