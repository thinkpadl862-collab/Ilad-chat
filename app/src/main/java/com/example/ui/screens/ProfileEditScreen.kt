package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ProfilePostEntity
import com.example.data.local.ReelEntity
import com.example.data.local.UserEntity
import com.example.data.model.AvatarColorPalette
import com.example.data.model.BannerPreset
import com.example.data.model.PremiumBadgeOptions
import com.example.data.model.StoryBgPalette
import com.example.data.model.UserStatus
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.bannerResForPreset
import com.example.ui.components.parseHexColor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.StatusBusy
import com.example.ui.theme.StatusInvisible
import com.example.ui.theme.StatusOnline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    user: UserEntity,
    userPosts: List<ProfilePostEntity>,
    userReels: List<ReelEntity>,
    lowRamMode: Boolean,
    onBack: () -> Unit,
    onSave: (String, String, String, String, UserStatus, String, String, String) -> Unit,
    onOpenPremium: () -> Unit,
    onTryUnlock20M: (String) -> Boolean,
    onPublishPost: (mediaType: String, mediaUri: String, caption: String, bgHex: String) -> Unit,
    onOpenPublishReelAi: () -> Unit,
    onOpenReelsTab: () -> Unit
) {
    val strings = LocalAppStrings.current
    BackHandler { onBack() }

    var displayName by remember(user.id) { mutableStateOf(user.displayName) }
    var username by remember(user.id) { mutableStateOf(user.username) }
    var colorHex by remember(user.id) { mutableStateOf(user.avatarColorHex) }
    var avatarUrl by remember(user.id) { mutableStateOf(user.avatarUrl) }
    var status by remember(user.id) { mutableStateOf(UserStatus.fromKey(user.status)) }
    var bio by remember(user.id) { mutableStateOf(user.bio) }
    var customBadge by remember(user.id) { mutableStateOf(user.customBadge) }
    var bannerPreset by remember(user.id) { mutableStateOf(user.bannerPreset) }
    var unlockCode by remember { mutableStateOf("") }
    var unlockError by remember { mutableStateOf(false) }
    var showPublishPostDialog by remember { mutableStateOf(false) }

    val hasPremium = user.hasActivePremium
    val bannerRes = bannerResForPreset(bannerPreset)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.editProfile, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Profile Card Preview
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            if (bannerRes != null && hasPremium && !lowRamMode) {
                                AsyncImage(
                                    model = bannerRes,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatar(
                                displayName = displayName.ifBlank { user.displayName },
                                colorHex = colorHex,
                                avatarUrl = avatarUrl,
                                size = 60.dp,
                                status = status,
                                lowRamMode = lowRamMode
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = displayName.ifBlank { user.displayName },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (user.isVerified) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = "Verified",
                                            tint = DardaCrimson,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (hasPremium) {
                                        PremiumBadgePill(text = customBadge, isGold = true)
                                    }
                                }
                                Text(
                                    text = "@${username.ifBlank { user.username }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = if (strings.isArabic) "${user.followersCountDisplay} متابع" else "${user.followersCountDisplay} followers",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (user.isVerified) PremiumGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (strings.isArabic) "${userPosts.size} منشور" else "${userPosts.size} posts",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (strings.isArabic) "${userReels.size} ريل" else "${userReels.size} reels",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (bio.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Publish Reel & Post Quick Actions + Profile Grid
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenPublishReelAi,
                        colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("profile_publish_reel_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (strings.isArabic) "نشر Reel" else "Publish Reel", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { showPublishPostDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("profile_publish_post_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (strings.isArabic) "نشر منشور" else "Publish Post", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                // User's Published Posts & Reels Grid
                if (userPosts.isNotEmpty() || userReels.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (strings.isArabic) "منشوراتك وريلزك" else "Your Posts & Reels",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val gridItems = buildList {
                            userReels.forEach { add(Triple("REEL", it.title, it.accentColorHex) to "") }
                            userPosts.forEach { add(Triple(it.mediaType, it.caption, it.bgColorHex) to it.mediaUri) }
                        }
                        gridItems.chunked(3).forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                rowItems.forEach { (meta, uri) ->
                                    val (type, label, hex) = meta
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(parseHexColor(hex))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                                            .clickable { if (type == "REEL") onOpenReelsTab() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (type == "IMAGE" && uri.isNotBlank() && !lowRamMode) {
                                            AsyncImage(model = uri, contentDescription = label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                        } else {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (type == "REEL") Icons.Rounded.Movie else Icons.Rounded.Image,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // 20M Followers Unlock Code ("2013") Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (user.isVerified) PremiumGold else DardaCrimson.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = if (user.isVerified) PremiumGold else DardaCrimson, modifier = Modifier.size(20.dp))
                            Text(
                                text = if (strings.isArabic) "تفعيل 20M متابع" else "Unlock 20M Followers",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (user.isVerified && user.followersCountDisplay == "20M") {
                            Text(
                                text = if (strings.isArabic) "حسابك موثق وعندك 20M متابع ✓" else "Verified with 20M followers ✓",
                                color = PremiumGold,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = unlockCode,
                                    onValueChange = {
                                        unlockCode = it
                                        unlockError = false
                                    },
                                    label = { Text(if (strings.isArabic) "أدخل الكود" else "Enter code") },
                                    singleLine = true,
                                    isError = unlockError,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f).testTag("unlock_20m_input")
                                )
                                Button(
                                    onClick = {
                                        val ok = onTryUnlock20M(unlockCode)
                                        if (ok) unlockCode = "" else unlockError = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(52.dp).testTag("unlock_20m_button")
                                ) {
                                    Text(if (strings.isArabic) "تفعيل" else "Unlock", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (unlockError) {
                                Text(
                                    text = if (strings.isArabic) "الكود غالط. حاول مرة أخرى." else "Invalid code.",
                                    color = DardaCrimson,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }

                // Core Identity Fields
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text(strings.displayName) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_display_name_input")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(strings.username) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = avatarUrl,
                    onValueChange = { avatarUrl = it },
                    label = { Text(strings.avatarUrlLabel) },
                    placeholder = { Text(strings.avatarUrlPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(strings.bioLabel) },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Avatar Color Swatches
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.chooseAvatarColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AvatarColorPalette.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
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

                // Status Selector (Online / Busy / Invisible)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple(UserStatus.ONLINE, strings.statusOnline, StatusOnline),
                            Triple(UserStatus.BUSY, strings.statusBusy, StatusBusy),
                            Triple(UserStatus.INVISIBLE, strings.statusInvisible, StatusInvisible)
                        ).forEach { (st, label, color) ->
                            val selected = status == st
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(
                                        1.5.dp,
                                        if (selected) color else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { status = st }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Premium Custom Badge & Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (hasPremium) PremiumGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.customBadgeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (!hasPremium) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = strings.premiumRequired,
                                    tint = PremiumGold,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onOpenPremium() }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PremiumBadgeOptions.forEach { badge ->
                                val selected = customBadge == badge && hasPremium
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) PremiumGold else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clickable {
                                            if (hasPremium) customBadge = badge else onOpenPremium()
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = strings.bannerPresetLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BannerPreset.entries.forEach { preset ->
                                val selected = bannerPreset == preset.key && hasPremium
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) DardaCrimson else MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clickable {
                                            if (hasPremium) bannerPreset = preset.key else onOpenPremium()
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = if (strings.isArabic) preset.labelAr else preset.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onSave(displayName, username, colorHex, avatarUrl, status, bio, customBadge, bannerPreset)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_button")
                ) {
                    Text(
                        text = strings.save,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (showPublishPostDialog) {
        PublishProfilePostDialog(
            onDismiss = { showPublishPostDialog = false },
            onPublish = { mediaType, mediaUri, caption, bgHex ->
                onPublishPost(mediaType, mediaUri, caption, bgHex)
                showPublishPostDialog = false
            }
        )
    }
}

@Composable
private fun PublishProfilePostDialog(
    onDismiss: () -> Unit,
    onPublish: (mediaType: String, mediaUri: String, caption: String, bgHex: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var caption by remember { mutableStateOf("") }
    var mediaUri by remember { mutableStateOf("") }
    var mediaType by remember { mutableStateOf("TEXT") }
    var bgHex by remember { mutableStateOf(StoryBgPalette.first()) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            mediaUri = uri.toString()
            mediaType = "IMAGE"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (strings.isArabic) "نشر منشور جديد" else "Publish New Post", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (strings.isArabic) "اختيار صورة من المعرض" else "Pick Image from Gallery")
                }
                if (mediaUri.isNotBlank()) {
                    Text(
                        text = if (strings.isArabic) "تم اختيار صورة ✓" else "Image selected ✓",
                        color = StatusOnline,
                        style = MaterialTheme.typography.labelSmall
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        StoryBgPalette.take(6).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(hex))
                                    .border(if (bgHex == hex) 3.dp else 1.dp, if (bgHex == hex) Color.White else MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { bgHex = hex }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(if (strings.isArabic) "اكتب وصف المنشور..." else "Write caption...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(mediaType, mediaUri, caption.trim(), bgHex) },
                enabled = caption.isNotBlank() || mediaUri.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DardaCrimson)
            ) {
                Text(if (strings.isArabic) "نشر" else "Publish", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

