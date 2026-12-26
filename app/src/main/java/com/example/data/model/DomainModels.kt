package com.example.data.model

enum class UserStatus(val key: String) {
    ONLINE("ONLINE"),
    BUSY("BUSY"),
    INVISIBLE("INVISIBLE");

    companion object {
        fun fromKey(key: String): UserStatus =
            entries.firstOrNull { it.key == key } ?: ONLINE
    }
}

enum class PremiumPlan(
    val key: String,
    val priceDh: Int,
    val durationDays: Int,
    val labelEn: String,
    val labelAr: String,
    val badgeTextEn: String,
    val badgeTextAr: String,
    val savingsEn: String = "",
    val savingsAr: String = ""
) {
    NONE(
        key = "NONE",
        priceDh = 0,
        durationDays = 0,
        labelEn = "Free",
        labelAr = "مجاني",
        badgeTextEn = "FREE",
        badgeTextAr = "مجاني"
    ),
    MONTH_1(
        key = "MONTH_1",
        priceDh = 20,
        durationDays = 30,
        labelEn = "1 Month",
        labelAr = "شهر واحد",
        badgeTextEn = "20 DH / MO",
        badgeTextAr = "20 درهم / شهر"
    ),
    MONTH_2(
        key = "MONTH_2",
        priceDh = 30,
        durationDays = 60,
        labelEn = "2 Months",
        labelAr = "شهرين",
        badgeTextEn = "30 DH / 2 MO",
        badgeTextAr = "30 درهم / شهرين",
        savingsEn = "Save 25%",
        savingsAr = "وفّر 25%"
    ),
    YEAR_1(
        key = "YEAR_1",
        priceDh = 200,
        durationDays = 365,
        labelEn = "1 Year",
        labelAr = "عام كامل",
        badgeTextEn = "200 DH / YR",
        badgeTextAr = "200 درهم / عام",
        savingsEn = "Best Value",
        savingsAr = "أحسن عرض"
    );

    val isPremium: Boolean get() = this != NONE

    companion object {
        fun fromKey(key: String): PremiumPlan =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class ChannelType(val key: String) {
    TEXT("TEXT"),
    VOICE("VOICE");

    companion object {
        fun fromKey(key: String): ChannelType =
            entries.firstOrNull { it.key == key } ?: TEXT
    }
}

enum class AppScreen {
    AUTH,
    MAIN,
    SETTINGS,
    PREMIUM,
    DEVELOPER,
    PROFILE_EDIT
}

enum class BannerPreset(val key: String, val labelEn: String, val labelAr: String) {
    NONE("none", "Minimal Dark", "أسود بسيط"),
    CRIMSON_WAVE("crimson_wave", "Crimson Ribbon", "موجة حمراء"),
    ZELLIGE_PULSE("zellige_pulse", "Atlas Pulse", "نبض أطلس"),
    STUDIO_WAVE("studio_wave", "Studio Sound", "صوت ستوديو");

    companion object {
        fun fromKey(key: String): BannerPreset =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

val AvatarColorPalette = listOf(
    "#E5253A", // Darda Crimson
    "#FFFFFF", // Crisp White (dark text)
    "#F59E0B", // Amber Gold
    "#10B981", // Emerald Green
    "#3B82F6", // Electric Blue
    "#EC4899", // Neon Rose
    "#8B5CF6", // Vivid Violet
    "#52525B"  // Carbon Slate
)

val PremiumBadgeOptions = listOf(
    "PRO",
    "VIP",
    "ATLAS",
    "OG",
    "MVP",
    "CASA"
)

data class AudioOutputDevice(
    val id: Int,
    val name: String,
    val typeLabelEn: String,
    val typeLabelAr: String,
    val isSpeaker: Boolean = false,
    val isBluetooth: Boolean = false
)

data class VoiceRoomParticipant(
    val id: String,
    val displayName: String,
    val username: String,
    val avatarColorHex: String,
    val isSelf: Boolean = false,
    val isSpeaking: Boolean = false,
    val isMuted: Boolean = false,
    val isDeafened: Boolean = false,
    val badge: String = ""
)

const val DEV_ACCOUNT_ID = "dev_imad_official"
const val FOLLOWERS_UNLOCK_CODE = "2013"

enum class MainTab {
    SERVERS,
    MESSAGES,
    REELS,
    CONTESTS,
    AI_ASSISTANT
}

object ReelCategories {
    const val ALL = "الكل"
    const val MRBEAST_AI = "MrBeast (AI)"
    const val SPEED_AI = "Speed (AI)"
    const val BERTUB_AI = "Bertub (AI)"
    const val BILAL_FRAYHA = "Bilal Frayha"
    const val RAW_SOUELT = "Raw Souelt"
    const val MOROCCAN_MEMES = "ميمز مغربية"

    val filterList = listOf(
        ALL,
        MRBEAST_AI,
        SPEED_AI,
        BERTUB_AI,
        BILAL_FRAYHA,
        RAW_SOUELT,
        MOROCCAN_MEMES
    )
    val creatorCategories = listOf(
        MRBEAST_AI,
        SPEED_AI,
        BERTUB_AI,
        BILAL_FRAYHA,
        RAW_SOUELT,
        MOROCCAN_MEMES
    )
}

enum class StoryFontStyle(val key: String, val labelEn: String, val labelAr: String) {
    BOLD("BOLD", "Bold", "عريض"),
    CLASSIC("CLASSIC", "Classic", "كلاسيك"),
    NEON("NEON", "Neon", "نيون"),
    TYPEWRITER("TYPEWRITER", "Typewriter", "آلة كاتبة");

    companion object {
        fun fromKey(key: String): StoryFontStyle =
            entries.firstOrNull { it.key == key } ?: BOLD
    }
}

val StoryBgPalette = listOf(
    "#E5253A", // Crimson
    "#141418", // Obsidian
    "#B3192B", // Deep Morocco Red
    "#10B981", // Atlas Emerald
    "#2563EB", // Chefchaouen Blue
    "#D97706", // Marrakesh Amber
    "#7C3AED"  // Night Violet
)

val StoryGradientPresets = listOf(
    "#E5253A" to "#141418", // Crimson Obsidian
    "#B3192B" to "#F59E0B", // Moroccan Sunset
    "#2563EB" to "#7C3AED", // Electric Dusk
    "#10B981" to "#0F172A", // Atlas Emerald
    "#EC4899" to "#E5253A", // Neon Rose
    "#0F172A" to "#334155"  // Stealth Slate
)

val StoryTextColorPalette = listOf(
    "#FFFFFF",
    "#0E0E11",
    "#F59E0B",
    "#E5253A",
    "#10B981",
    "#38BDF8"
)

val StoryStickerPalette = listOf(
    "🔥", "👑", "🇲🇦", "⚡", "😂", "🎮", "💎", "🎵", "💯", "🚀", "❤️", "✨"
)

val MusicGenres = listOf(
    "Moroccan Rap",
    "Chaabi",
    "Rai",
    "Gnawa",
    "Trap",
    "Custom"
)

