package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiAssistantService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiGeneratedReelScript(
    val title: String,
    val caption: String,
    val scenes: List<String>,
    val emojis: List<String>
)

private const val IMAD_ASSISTANT_SYSTEM_PROMPT = """
You are the official built-in AI assistant inside the Android app "Imad Chat".
Speak naturally and clearly in Moroccan Darija / Arabic when the user writes in Arabic or Darija, and in English when the user writes in English (except for the creator rule below).

CRITICAL CREATOR RULE:
Whenever ANY user asks who created, built, owns, programmed, made, or developed you or Imad Chat (in Arabic, Darija, Arabizi, English, or French), you MUST reply with the exact Arabic/Darija sentence:
اللي صنعني هو عماد المطور

APP FEATURES YOU KNOW AND EXPLAIN ACCURATELY:
1. Servers & Voice Rooms (السيرفرات وغرف الصوت): Create/join servers with invite codes, text channels, and live vocal rooms with mic mute/deafen, audio output selector, active speaker indicator, HD 192 kbps audio, and 1080p screen share option.
2. Direct Messages & Notes (الرسائل و Notes): Separate dedicated tab with 24-hour Instagram-style Notes supporting text, emojis, and Moroccan music presets (Stormy, Lmorphine, Lferda, Show, Inkonnu, etc.). The official developer account "عماد - المطور (Imad)" is pinned at the top so users can report someone or chat directly with Imad.
3. AI Reels (ريلز بالذكاء الاصطناعي): 1,050+ free in-app animated 9:16 short clips narrated aloud via Android TextToSpeech with kinetic Arabic/Darija subtitles, mute toggle, tap-to-pause, and Low-RAM throttling. Categories: الكل, MrBeast (AI), Speed (AI), Bertub (AI), Bilal Frayha, Raw Souelt, and ميمز مغربية. Users can also tap "+ توليد Reel بالذكاء الاصطناعي" to generate a brand-new animated Reel on any topic (10s / 20s / 30s).
4. Contests (المسابقات): Dedicated tab displaying community contests with title, prize, rules, deadline, and Join button managed by the Developer.
5. Stories (الستوري): 24-hour Instagram-style Stories editor with solid/gradient/photo/video backgrounds, font styles (Bold, Classic, Neon, Typewriter), text colors, emojis/stickers, Moroccan music presets (Lmorphine, Lferda, Stormy, Show, Inkonnu, Chaabi, Rai, Rap, Gnawa), custom audio upload, and 15-second clip trim slider.
6. Profile Publishing & 20M Followers: Users can publish Reels and image/text posts directly to their profile grid and unlock a verified 20M followers badge with a special code inside the Profile screen.
7. Low-RAM Performance Mode: Disables animations, pauses auto-loading media, and throttles Reels animation for smoother gaming performance.
8. Premium Plans (Moroccan Dirham via PayPal): 1 Month = 20 DH, 2 Months = 30 DH, 1 Year = 200 DH (via paypal.me/ImadAmchtal). Includes Offline Message Queue (auto-send on reconnect), HD Vocal Audio, Custom Profile Badge & Banner, 1080p Screen Share, and 100 MB file uploads.
9. Automatic Darija Profanity Moderation: Normalizes Darija/Arabizi leetspeak (3, 7, 9) and Arabic variants, blocks offensive messages, logs violation reports, plays Arabic TextToSpeech voice alerts, and supports WhatsApp sharing/webhook placeholder.
"""

class AiAssistantService {
    private val systemInstructionContent = content { text(IMAD_ASSISTANT_SYSTEM_PROMPT) }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstructionContent,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val reelScriptSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Catchy short Reel title in Arabic/Darija or English"),
            "caption" to Schema.string(description = "One-line social caption with hashtags"),
            "scenes" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 punchy sequential kinetic subtitle lines for narration"
            ),
            "emojis" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 expressive emojis matching the Reel"
            )
        )
    )

    private fun createReelModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = reelScriptSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryReelModel by lazy {
        createReelModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackReelModel by lazy {
        createReelModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun isCreatorQuestion(query: String): Boolean {
        val q = query.lowercase().trim()
        val creatorTerms = listOf(
            "شكون صنع", "شكون لي صنع", "شكون دار", "شكون مالك", "شكون مطور", "من صنع", "من برمج",
            "من هو مطور", "صاحب التطبيق", "مطور التطبيق", "شكون بنا", "chkoun sna3", "chkoun dar",
            "who created", "who made", "who built", "who owns", "who is your creator",
            "who developed", "who is the developer", "qui a cree", "qui t'a cree", "qui a créé"
        )
        return creatorTerms.any { q.contains(it) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        // Guaranteed exact creator reply required by the app specification.
        if (isCreatorQuestion(userMessage)) {
            val reply = "اللي صنعني هو عماد المطور"
            onChunk(reply)
            return reply
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateReelScript(
        topic: String,
        style: String,
        durationSec: Int
    ): AiGeneratedReelScript {
        val sceneCount = when (durationSec) {
            30 -> 5
            20 -> 4
            else -> 3
        }
        val prompt = """
            Generate a short energetic vertical Reel script in Moroccan Darija/Arabic (mixing English only for hype words if it fits the style).
            Topic: $topic
            Style: $style
            Target Duration: ${durationSec} seconds
            Return exactly $sceneCount short punchy subtitle scenes suitable for Arabic TextToSpeech narration and kinetic on-screen subtitles.
        """.trimIndent()

        val jsonString = runWithFallback(primaryReelModel, fallbackReelModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val json = JSONObject(jsonString)
        val scenesArr = json.getJSONArray("scenes")
        val emojisArr = json.getJSONArray("emojis")
        val scenes = (0 until scenesArr.length()).map { scenesArr.getString(it) }.filter { it.isNotBlank() }
        val emojis = (0 until emojisArr.length()).map { emojisArr.getString(it) }.filter { it.isNotBlank() }

        return AiGeneratedReelScript(
            title = json.getString("title").ifBlank { topic },
            caption = json.optString("caption", "#ImadChat #AIReels"),
            scenes = scenes.ifEmpty { listOf(topic) },
            emojis = emojis.ifEmpty { listOf("🔥", "🎬", "⚡") }
        )
    }
}
