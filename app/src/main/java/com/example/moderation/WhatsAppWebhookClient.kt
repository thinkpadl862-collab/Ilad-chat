package com.example.moderation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.ViolationReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder

sealed class WebhookDispatchResult {
    data object PlaceholderReady : WebhookDispatchResult()
    data object Sent : WebhookDispatchResult()
    data class Failed(val reason: String) : WebhookDispatchResult()
}

/**
 * Clean WhatsApp Business Cloud API webhook / Cloud Function hook.
 *
 * SECURITY NOTE:
 * Do NOT embed Meta Graph API access tokens or WhatsApp Phone Number IDs in the Android APK.
 * Instead, point [WEBHOOK_ENDPOINT_URL] to your own HTTPS Cloud Function / backend endpoint that:
 *   1. Receives this report payload (plus optional uploaded voice alert WAV bytes),
 *   2. Uploads the audio to Meta Graph API: POST https://graph.facebook.com/v20.0/{PHONE_NUMBER_ID}/media,
 *   3. Sends the WhatsApp voice message:   POST https://graph.facebook.com/v20.0/{PHONE_NUMBER_ID}/messages
 *      with payload { "messaging_product": "whatsapp", "to": recipientPhone, "type": "audio", "audio": { "id": mediaId } }.
 */
object WhatsAppWebhookClient {
    const val DEFAULT_ALERT_PHONE = "+212718077100"

    // Leave blank until your Cloud Function webhook URL is deployed.
    const val WEBHOOK_ENDPOINT_URL = ""

    private val client = OkHttpClient()

    suspend fun dispatchVoiceReport(
        report: ViolationReportEntity,
        destinationPhone: String,
        audioFile: File?
    ): WebhookDispatchResult = withContext(Dispatchers.IO) {
        val targetPhone = destinationPhone.trim().ifEmpty { DEFAULT_ALERT_PHONE }

        if (WEBHOOK_ENDPOINT_URL.isBlank()) {
            // Webhook URL not yet configured — fallback "Share Report to WhatsApp" remains available in Developer Panel.
            return@withContext WebhookDispatchResult.PlaceholderReady
        }

        try {
            val payload = JSONObject().apply {
                put("event", "imad_chat_profanity_violation")
                put("recipient_phone_e164", targetPhone)
                put("report_id", report.id)
                put("username", report.username)
                put("display_name", report.displayName)
                put("server_name", report.serverName)
                put("channel_name", report.channelName)
                put("matched_word", report.matchedWord)
                put("message_text", report.messageText)
                put("spoken_summary_ar", report.spokenSummaryAr)
                put("timestamp", report.timestamp)
                put("audio_available", audioFile?.exists() == true)
                if (audioFile?.exists() == true) {
                    put("audio_filename", audioFile.name)
                }
            }
            val request = Request.Builder()
                .url(WEBHOOK_ENDPOINT_URL)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    WebhookDispatchResult.Sent
                } else {
                    WebhookDispatchResult.Failed("HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            WebhookDispatchResult.Failed(e.message ?: "network_error")
        }
    }

    fun buildFormattedShareText(report: ViolationReportEntity): String {
        return buildString {
            appendLine("🚨 Imad Chat — Violation Report")
            appendLine("User: @${report.username} (${report.displayName})")
            appendLine("Server: ${report.serverName}")
            appendLine("Room: #${report.channelName}")
            appendLine("Rule Matched: ${report.matchedWord}")
            appendLine("Message: ${report.messageText}")
            appendLine()
            append(report.spokenSummaryAr)
        }
    }

    fun shareToWhatsApp(context: Context, phoneE164: String, report: ViolationReportEntity): Boolean {
        val text = buildFormattedShareText(report)
        val digitsOnly = phoneE164.filter { it.isDigit() }
        val encoded = URLEncoder.encode(text, "UTF-8")

        // First attempt: direct wa.me deep link to destination alert number
        if (digitsOnly.length >= 8) {
            val waUri = Uri.parse("https://wa.me/$digitsOnly?text=$encoded")
            val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(waIntent)
                return true
            } catch (_: Exception) {
                // Fall back to standard ACTION_SEND share sheet
            }
        }

        // Fallback: Android Share Sheet (preferring WhatsApp if available)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(Intent.createChooser(sendIntent, "Share Report to WhatsApp").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            true
        } catch (_: Exception) {
            false
        }
    }
}
