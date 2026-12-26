package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ContestEntity
import com.example.ui.components.PremiumBadgePill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.PremiumGold

@Composable
fun DeveloperContestsTab(
    contests: List<ContestEntity>,
    onUpsertContest: (id: String?, title: String, prize: String, rules: String, deadline: String) -> Unit,
    onDeleteContest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var prize by remember { mutableStateOf("") }
    var rules by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "contest_form") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = PremiumGold)
                        Text(
                            text = if (editingId == null) {
                                if (strings.isArabic) "إضافة مسابقة جديدة" else "Post New Contest"
                            } else {
                                if (strings.isArabic) "تعديل المسابقة" else "Edit Contest"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (strings.isArabic) "عنوان المسابقة" else "Contest Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prize,
                        onValueChange = { prize = it },
                        label = { Text(if (strings.isArabic) "الجائزة" else "Prize") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rules,
                        onValueChange = { rules = it },
                        label = { Text(if (strings.isArabic) "الشروط والقواعد" else "Rules") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text(if (strings.isArabic) "آخر أجل (مثلاً 30 Jan 2027)" else "Deadline (e.g. 30 Jan 2027)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpsertContest(
                                editingId,
                                title.trim(),
                                prize.trim(),
                                rules.trim(),
                                deadline.trim()
                            )
                            editingId = null
                            title = ""
                            prize = ""
                            rules = ""
                            deadline = ""
                        },
                        enabled = title.isNotBlank() && prize.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (editingId == null) {
                                if (strings.isArabic) "نشر المسابقة" else "Publish Contest"
                            } else strings.save,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        items(contests, key = { it.id }) { c ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        PremiumBadgePill(text = c.prize, isGold = true)
                        Text(c.deadline, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        editingId = c.id
                        title = c.title
                        prize = c.prize
                        rules = c.rules
                        deadline = c.deadline
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = PremiumGold)
                    }
                    IconButton(onClick = { onDeleteContest(c.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.delete, tint = DardaCrimson)
                    }
                }
            }
        }
    }
}
