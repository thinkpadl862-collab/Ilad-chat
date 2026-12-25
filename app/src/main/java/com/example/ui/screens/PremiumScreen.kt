package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserEntity
import com.example.data.model.PremiumPlan
import com.example.ui.components.PremiumBadgePill
import com.example.ui.components.formatShortDate
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.DardaCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PremiumGold
import com.example.ui.theme.StatusOnline

private const val PAYPAL_BASE_URL = "https://paypal.me/ImadAmchtal"
private const val PAYPAL_DISPLAY_LINK = "paypal.me/ImadAmchtal"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    user: UserEntity,
    lowRamMode: Boolean,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    BackHandler { onBack() }

    val activePlan = PremiumPlan.fromKey(user.premiumPlan).takeIf { user.hasActivePremium } ?: PremiumPlan.NONE
    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_premium_banner_1798222486673)
    } else {
        null
    }

    fun openPayPalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            onShowMessage(strings.paypalOpenError)
        } catch (_: Exception) {
            onShowMessage(strings.paypalOpenError)
        }
    }

    fun copyPayPalLink() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("PayPal", PAYPAL_BASE_URL))
        onShowMessage(strings.linkCopied)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.premiumTitle, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("premium_back_button")) {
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                if (!lowRamMode) {
                    AsyncImage(
                        model = R.drawable.img_premium_banner_1798222486673,
                        contentDescription = strings.premiumTitle,
                        placeholder = previewBanner,
                        error = previewBanner,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = PremiumGold,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = strings.premiumTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.premiumSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Active Plan Status Chip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (activePlan.isPremium) StatusOnline.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (activePlan.isPremium) StatusOnline else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = strings.activePlanLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (activePlan.isPremium) {
                                    "${if (strings.isArabic) activePlan.labelAr else activePlan.labelEn} — ${activePlan.priceDh} DH"
                                } else {
                                    strings.freePlanLabel
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (activePlan.isPremium) StatusOnline else MaterialTheme.colorScheme.onBackground
                            )
                        }
                        if (activePlan.isPremium && user.premiumExpiresAt > 0L) {
                            Text(
                                text = "${strings.expiresOn} ${formatShortDate(user.premiumExpiresAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = JetBrainsMonoFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Exact Moroccan Dirham Pricing Plans with PayPal Checkout URLs
                listOf(PremiumPlan.MONTH_1, PremiumPlan.MONTH_2, PremiumPlan.YEAR_1).forEach { plan ->
                    val isCurrent = activePlan == plan
                    val isHighlighted = plan == PremiumPlan.YEAR_1 || plan == PremiumPlan.MONTH_2
                    val checkoutUrl = "$PAYPAL_BASE_URL/${plan.priceDh}"
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isCurrent || plan == PremiumPlan.YEAR_1) 2.dp else 1.dp,
                                color = when {
                                    isCurrent -> DardaCrimson
                                    plan == PremiumPlan.YEAR_1 -> PremiumGold
                                    else -> MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (strings.isArabic) plan.labelAr else plan.labelEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val savings = if (strings.isArabic) plan.savingsAr else plan.savingsEn
                                        if (savings.isNotBlank()) {
                                            PremiumBadgePill(text = savings, isGold = plan == PremiumPlan.YEAR_1)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${plan.priceDh} DH",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isHighlighted) PremiumGold else DardaCrimson
                                    )
                                }
                                if (isCurrent) {
                                    PremiumBadgePill(text = strings.currentPlanBtn, isGold = false)
                                }
                            }

                            Button(
                                onClick = { openPayPalUrl(checkoutUrl) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (plan == PremiumPlan.YEAR_1) PremiumGold else DardaCrimson,
                                    contentColor = if (plan == PremiumPlan.YEAR_1) Color.Black else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("paypal_checkout_${plan.key}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${strings.payWithPayPalBtn} (${plan.priceDh} DH)",
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Copyable Direct PayPal Link Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, DardaCrimson.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = strings.paypalLinkTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = PAYPAL_DISPLAY_LINK,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { copyPayPalLink() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("copy_paypal_link_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = strings.copyLink,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.copyLink, fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = { openPayPalUrl(PAYPAL_BASE_URL) },
                                modifier = Modifier.testTag("open_paypal_base_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = strings.paypalLinkTitle,
                                    tint = DardaCrimson
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.premiumNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.perksTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                PerkRow(Icons.Rounded.ScheduleSend, strings.perkQueueTitle, strings.perkQueueDesc)
                PerkRow(Icons.Rounded.GraphicEq, strings.perkVocalTitle, strings.perkVocalDesc)
                PerkRow(Icons.Rounded.Badge, strings.perkProfileTitle, strings.perkProfileDesc)
                PerkRow(Icons.Rounded.PresentToAll, strings.perkScreenTitle, strings.perkScreenDesc)
                PerkRow(Icons.Rounded.CloudUpload, strings.perkUploadTitle, strings.perkUploadDesc)

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PerkRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DardaCrimson.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = DardaCrimson, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
