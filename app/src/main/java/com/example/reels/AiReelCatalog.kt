package com.example.reels

import com.example.data.local.ReelEntity
import com.example.data.model.ReelCategories

/**
 * Deterministically generates 1,080 unique, immediately playable AI-animated 9:16 Reels
 * in memory (zero DB bloat, instant startup, offline-ready).
 *
 * Breakdown:
 * - MrBeast (AI): 260 clips
 * - Speed (AI): 260 clips
 * - Bertub (AI): 260 clips
 * - Bilal Frayha: 100 clips
 * - Raw Souelt: 100 clips
 * - ميمز مغربية: 100 clips
 * Total: 1,080 playable animated clips
 */
object AiReelCatalog {

    private data class ColorPair(val primary: String, val secondary: String)

    private val beastColors = listOf(
        ColorPair("#E5253A", "#141418"),
        ColorPair("#F59E0B", "#1F1206"),
        ColorPair("#10B981", "#071C15"),
        ColorPair("#2563EB", "#09132E"),
        ColorPair("#DC2626", "#26080B")
    )

    private val speedColors = listOf(
        ColorPair("#EF4444", "#0D0D12"),
        ColorPair("#F97316", "#1C0C04"),
        ColorPair("#EAB308", "#181303"),
        ColorPair("#EC4899", "#1E0614"),
        ColorPair("#E5253A", "#1E1E26")
    )

    private val bertubColors = listOf(
        ColorPair("#8B5CF6", "#120A24"),
        ColorPair("#06B6D4", "#061A20"),
        ColorPair("#E5253A", "#150D12"),
        ColorPair("#22C55E", "#081C10"),
        ColorPair("#F43F5E", "#1A070D")
    )

    private val bilalColors = listOf(
        ColorPair("#E5253A", "#10080A"),
        ColorPair("#B91C1C", "#190B0E"),
        ColorPair("#F59E0B", "#141008"),
        ColorPair("#6366F1", "#0D0E1F")
    )

    private val rawColors = listOf(
        ColorPair("#2563EB", "#0B1120"),
        ColorPair("#0D9488", "#061A18"),
        ColorPair("#E5253A", "#121216"),
        ColorPair("#4F46E5", "#0B0A1F")
    )

    private val memeColors = listOf(
        ColorPair("#D97706", "#1A1205"),
        ColorPair("#E5253A", "#1A090C"),
        ColorPair("#7C3AED", "#130924"),
        ColorPair("#059669", "#051912")
    )

    private val beastChallenges = listOf(
        "تحدي البقاء 24 ساعة",
        "آخر واحد يخرج كيربح",
        "صندوق الغموض الذهبي",
        "مسابقة أسرع سكواد",
        "تحدي الطوموبيل الجديدة",
        "بنيت أكبر سيتاب جيمينغ",
        "دخلت لجزيرة فـ المغرب",
        "تحدي الضحك ممنوع",
        "مليون خطوة فـ نهار واحد",
        "غرفة الليزر المستحيلة",
        "سباق الهروب من المتاهة",
        "تحدي الطبخ بلا وصفة",
        "أغلى كادو للمتابعين",
        "اختبار الثقة مع الصحاب",
        "تحدي 100 زر غامض",
        "ليلة كاملة فـ الصحراء",
        "مسابقة الدقة بالكرة",
        "تحدي الصمت التام",
        "أول واحد يلقى المفتاح",
        "مفاجأة لمتابع عشوائي"
    )

    private val beastRewards = listOf(
        "10,000 درهم",
        "iPhone جديد",
        "PC Gaming خارق",
        "20,000 درهم",
        "سيارة أحلامك",
        "رحلة VIP لمراكش",
        "PS5 مع 10 ألعاب",
        "50,000 درهم",
        "شاشة 240Hz",
        "جائزة مفاجئة",
        "مليون سنتيم",
        "ستوديو كامل",
        "5,000 درهم كاش"
    )

    private val speedReactions = listOf(
        "رياكشن ناري على هدف خيالي",
        "ملي شاف أسرع مراوغة فـ العالم",
        "تحدي رونالدو وحكيمي المباشر",
        "ردة فعل بعد هدف فـ الدقيقة 95",
        "لحظة الصدمة فـ لايف الجيمينغ",
        "سرعة البرق فـ تحدي الفيفا",
        "احتفالية SIUUU بأعلى صوت",
        "أغرب غليتش شافو فـ اللعبة",
        "مواجهة واحد ضد واحد نارية",
        "ملي كيتقطع الريزو فـ الفينال",
        "أسرع ردة فعل على ميم مغربي",
        "تحدي نطق الدارجة بسرعة",
        "لحظة الفوز بالبطولة العالمية",
        "انفجار الحماس مع السكواد",
        "صدمة التشكيلة الذهبية فـ FIFA",
        "قفزة جنونية فـ آخر ثانية",
        "اكتشاف أسرع لاعب فـ المغرب",
        "رياكشن على لقطة أسطورية",
        "تحدي النطة على الطاولة",
        "لحظة ما يصدقهاش العقل"
    )

    private val speedHypes = listOf(
        "LIVE · 999 BPM",
        "SIUUU MAX",
        "HYPE x100",
        "ULTRA ENERGY",
        "NO WAY BRO",
        "CLUTCH 99+",
        "FAST MODE",
        "GOAL RUSH",
        "TURBO LIVE",
        "MADNESS",
        "KING MODE",
        "ZERO SLEEP",
        "BOOM LIVE"
    )

    private val bertubSkits = listOf(
        "POV: ملي كتقول لـ صاحبك راني قريب",
        "مقلب التليفون فـ وسط القهوة",
        "ملي كيدخل عليك الأخ الصغير فـ اللايف",
        "كواليس تصوير أول ريل فـ الدار",
        "أسرع فشل تاريخي فـ المطبخ",
        "الفرق بين الخطة والواقع",
        "ملي كتنسى الميك مفتوح فـ الفوكال",
        "ردة فعل الوالدة ملي كتسمع الغوت",
        "تحدي تقليد الأصوات فـ 10 ثواني",
        "أخطر فكرة قبل الامتحان",
        "ملي كتلقى آخر طروفة فـ البيتزا",
        "سوء تفاهم مضحك مع مول الحانوت",
        "POV: دخلتي لغرفة الغيمرز بالغلط",
        "ملي كتحاول تكون جدي مع صحابك",
        "خطة الهروب من الروتين",
        "أغرب مكالمة فـ الصباح بكري",
        "مقلب الستوري السريعة",
        "ملي كتطلب خدمة بسيطة وتولي كارثة",
        "سباق الأناقة فـ 5 ثواني",
        "لقطة ضحك ما كتوقفش"
    )

    private val bertubTwists = listOf(
        "والنهاية صدمات الجميع!",
        "تقلبات القصة فـ ثانية!",
        "الضحك مضمون حتى الأخير!",
        "ما توقعناش هاد اللقطة!",
        "عاود تفرج من الأول!",
        "هادشي وقع بصح!",
        "أقوى بلوت تويست!",
        "طاغي صاحبك اللي كيديرها!",
        "لقطة ما كتعوضش!",
        "ضحكة من القلب!",
        "دير لايك إيلا طرات ليك!",
        "فين مشينا بهاد الجيل!",
        "اسمع شنو وقع من بعد!"
    )

    private val bilalTopics = listOf(
        "فريستايل ليل كازا",
        "جلسة ستوديو نارية",
        "كلمات من القلب بالدارجة",
        "إيقاع الهوك الجديد",
        "رسالة للشباب الطموح",
        "لحظة إبداع فـ المايك",
        "تجربة بيت راب مغربي",
        "كواليس التحضير للعمل",
        "مقطع حصري لناس Imad Chat",
        "أجواء المساء والموسيقى"
    )

    private val rawTopics = listOf(
        "جولة فـ سيتاب الجيمينغ",
        "أحسن إعدادات الأداء السريع",
        "سر المونتاج السلس 9:16",
        "تحدي رفع الفريمات",
        "كواليس هندسة الصوت",
        "مقارنة سريعة للميكات",
        "نصائح لصناع المحتوى",
        "تصوير ليلي سينمائي",
        "خدع الانتقالات السريعة",
        "تجربة سماعات الجيمينغ"
    )

    private val memeTopics = listOf(
        "ملي البنغ كيوصل 999 فـ الفينال",
        "مول الحانوت والريزو ديال 3G",
        "صاحبك اللي كيقول غانلعب غير ماتش",
        "الوالدة ملي كترسل ليك صوتية 5 دقائق",
        "ملي كتكون جيعان ومالقيتي والو",
        "أتاي المغربي فـ عز الصيف",
        "الدخول للماتش بلا مايك",
        "الامتحان ملي كتلقى سؤال غريب",
        "صوت المنبه نهار الاثنين",
        "ملي كيدوز الكونيكسيون بالقطرة"
    )

    private val suffixes = listOf(
        "النسخة الذهبية", "الجولة الأولى", "التحدي الخارق", "الجزء السري",
        "بث مباشر", "لقطة اليوم", "تريند المغرب", "نسخة VIP",
        "آخر فرصة", "إصدار خاص"
    )

    val allGeneratedReels: List<ReelEntity> by lazy {
        val list = ArrayList<ReelEntity>(1080)
        val baseTime = 1_760_000_000_000L

        // 260 MrBeast (AI)
        for (i in 0 until 260) {
            val ch = beastChallenges[i % beastChallenges.size]
            val rw = beastRewards[(i / 20 + i) % beastRewards.size]
            val c = beastColors[i % beastColors.size]
            val dur = when (i % 3) {
                0 -> 10
                1 -> 20
                else -> 30
            }
            val lines = listOf(
                "$ch — #${i + 1}",
                "الجائزة اليوم: $rw!",
                "العد التنازلي بدا دابا: 3.. 2.. 1!",
                "شكون غايفوز فـ هاد التحدي؟"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_beast_$i",
                    title = "$ch · $rw",
                    creatorName = "MrBeast (AI)",
                    category = ReelCategories.MRBEAST_AI,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "🔥 تحدي #$i • ربح $rw • #MrBeastAI #ImadChat",
                    likesCount = 1400 + (i * 37) % 18500,
                    isLikedByMe = false,
                    durationSec = dur,
                    animStyle = 0,
                    scriptLines = lines,
                    emojisCsv = "💰,🔥,🏆,⚡,🎉",
                    hudBadge = "PRIZE: $rw",
                    createdAt = baseTime - i * 10_000L
                )
            )
        }

        // 260 Speed (AI)
        for (i in 0 until 260) {
            val rx = speedReactions[i % speedReactions.size]
            val hype = speedHypes[(i / 20 + i) % speedHypes.size]
            val c = speedColors[i % speedColors.size]
            val dur = if (i % 2 == 0) 10 else 20
            val lines = listOf(
                "$rx!",
                "أووه ماي غاااد! شوف هاد اللقطة!",
                "SIUUU! حماس واصل للماكس!",
                "واش شفتي السرعة؟ #${i + 1}"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_speed_$i",
                    title = "$rx #${i + 1}",
                    creatorName = "Speed (AI)",
                    category = ReelCategories.SPEED_AI,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "⚡ $hype • #SpeedAI #Morocco #ImadChat",
                    likesCount = 2100 + (i * 41) % 24000,
                    isLikedByMe = false,
                    durationSec = dur,
                    animStyle = 1,
                    scriptLines = lines,
                    emojisCsv = "⚡,⚽,😱,🔥,👑",
                    hudBadge = hype,
                    createdAt = baseTime - i * 10_000L - 1000L
                )
            )
        }

        // 260 Bertub (AI)
        for (i in 0 until 260) {
            val sk = bertubSkits[i % bertubSkits.size]
            val tw = bertubTwists[(i / 20 + i) % bertubTwists.size]
            val c = bertubColors[i % bertubColors.size]
            val dur = when (i % 3) {
                0 -> 10
                1 -> 20
                else -> 30
            }
            val lines = listOf(
                sk,
                "تفرج مزيان فـ التفاصيل...",
                tw,
                "شاركها مع صاحبك دابا 😂"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_bertub_$i",
                    title = "$sk",
                    creatorName = "Bertub (AI)",
                    category = ReelCategories.BERTUB_AI,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "🎭 $tw • #BertubAI #Comedy #ImadChat",
                    likesCount = 980 + (i * 29) % 15000,
                    isLikedByMe = false,
                    durationSec = dur,
                    animStyle = 2,
                    scriptLines = lines,
                    emojisCsv = "😂,🎭,🤣,💥,👀",
                    hudBadge = "POV #${i + 1}",
                    createdAt = baseTime - i * 10_000L - 2000L
                )
            )
        }

        // 100 Bilal Frayha
        for (i in 0 until 100) {
            val tp = bilalTopics[i % bilalTopics.size]
            val sf = suffixes[i / 10]
            val c = bilalColors[i % bilalColors.size]
            val lines = listOf(
                "Bilal Frayha · $tp",
                "$sf — طاقة حقيقية فـ المايك",
                "اسمع الإيقاع وعيش اللحظة 🎤",
                "خلي رأيك فـ التعليقات!"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_bilal_$i",
                    title = "$tp · $sf",
                    creatorName = "Bilal Frayha",
                    category = ReelCategories.BILAL_FRAYHA,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "🎤 $tp ($sf) • #BilalFrayha #ImadChat",
                    likesCount = 1200 + (i * 53) % 9500,
                    isLikedByMe = false,
                    durationSec = if (i % 2 == 0) 20 else 10,
                    animStyle = 3,
                    scriptLines = lines,
                    emojisCsv = "🎤,🔥,🇲🇦,🎶,💯",
                    hudBadge = "BILAL #${i + 1}",
                    createdAt = baseTime - i * 10_000L - 3000L
                )
            )
        }

        // 100 Raw Souelt
        for (i in 0 until 100) {
            val tp = rawTopics[i % rawTopics.size]
            val sf = suffixes[i / 10]
            val c = rawColors[i % rawColors.size]
            val lines = listOf(
                "Raw Souelt · $tp",
                "$sf بجودة نقية وسريعة",
                "أفضل أداء للجيمرز فـ Low-RAM 🎮",
                "جربها وقول لينا النتيجة!"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_raw_$i",
                    title = "$tp · $sf",
                    creatorName = "Raw Souelt",
                    category = ReelCategories.RAW_SOUELT,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "🎧 $tp ($sf) • #RawSouelt #ImadChat",
                    likesCount = 780 + (i * 47) % 8800,
                    isLikedByMe = false,
                    durationSec = 10 + (i % 3) * 10,
                    animStyle = 4,
                    scriptLines = lines,
                    emojisCsv = "🎮,🎧,⚡,✨,🚀",
                    hudBadge = "RAW #${i + 1}",
                    createdAt = baseTime - i * 10_000L - 4000L
                )
            )
        }

        // 100 Moroccan Memes (ميمز مغربية)
        for (i in 0 until 100) {
            val tp = memeTopics[i % memeTopics.size]
            val sf = suffixes[i / 10]
            val c = memeColors[i % memeColors.size]
            val lines = listOf(
                tp,
                "واقعي مية فـ المية 😂",
                "كلاسيك مغربية — $sf",
                "طاغي صاحبك دابا!"
            ).joinToString("|")
            list.add(
                ReelEntity(
                    id = "ai_meme_$i",
                    title = "$tp · #${i + 1}",
                    creatorName = "ميمز مغربية",
                    category = ReelCategories.MOROCCAN_MEMES,
                    videoUrl = "",
                    sourceType = "AI_ANIM",
                    accentColorHex = c.primary,
                    secondaryColorHex = c.secondary,
                    caption = "😂 $tp • #ميمز_مغربية #المغرب #ImadChat",
                    likesCount = 2400 + (i * 61) % 21000,
                    isLikedByMe = false,
                    durationSec = if (i % 2 == 0) 10 else 20,
                    animStyle = 5,
                    scriptLines = lines,
                    emojisCsv = "😂,🇲🇦,🤣,🍵,💀",
                    hudBadge = "MEME #${i + 1}",
                    createdAt = baseTime - i * 10_000L - 5000L
                )
            )
        }

        list
    }
}
