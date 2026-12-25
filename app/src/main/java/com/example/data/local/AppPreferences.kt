package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.moderation.ProfanityFilter
import com.example.moderation.WhatsAppWebhookClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "darda_prefs")

data class UserPrefs(
    val currentUserId: String = "",
    val isArabicRtl: Boolean = true,
    val isDarkMode: Boolean = true,
    val lowRamMode: Boolean = false,
    val simulatedOffline: Boolean = false,
    val blockedWordsCsv: String = ProfanityFilter.serializeWordList(ProfanityFilter.defaultBlockedWords),
    val whatsappAlertNumber: String = WhatsAppWebhookClient.DEFAULT_ALERT_PHONE
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        val IS_ARABIC_RTL = booleanPreferencesKey("is_arabic_rtl")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val LOW_RAM_MODE = booleanPreferencesKey("low_ram_mode")
        val SIMULATED_OFFLINE = booleanPreferencesKey("simulated_offline")
        val BLOCKED_WORDS_CSV = stringPreferencesKey("blocked_words_csv")
        val WHATSAPP_ALERT_NUMBER = stringPreferencesKey("whatsapp_alert_number")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            currentUserId = prefs[Keys.CURRENT_USER_ID] ?: "",
            isArabicRtl = prefs[Keys.IS_ARABIC_RTL] ?: false,
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            lowRamMode = prefs[Keys.LOW_RAM_MODE] ?: false,
            simulatedOffline = prefs[Keys.SIMULATED_OFFLINE] ?: false,
            blockedWordsCsv = prefs[Keys.BLOCKED_WORDS_CSV]
                ?: ProfanityFilter.serializeWordList(ProfanityFilter.defaultBlockedWords),
            whatsappAlertNumber = prefs[Keys.WHATSAPP_ALERT_NUMBER]
                ?: WhatsAppWebhookClient.DEFAULT_ALERT_PHONE
        )
    }

    suspend fun setCurrentUserId(userId: String) {
        context.dataStore.edit { it[Keys.CURRENT_USER_ID] = userId }
    }

    suspend fun setArabicRtl(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_ARABIC_RTL] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_MODE] = enabled }
    }

    suspend fun setLowRamMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOW_RAM_MODE] = enabled }
    }

    suspend fun setSimulatedOffline(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SIMULATED_OFFLINE] = enabled }
    }

    suspend fun setBlockedWordsCsv(csv: String) {
        context.dataStore.edit { it[Keys.BLOCKED_WORDS_CSV] = csv }
    }

    suspend fun setWhatsAppAlertNumber(phone: String) {
        context.dataStore.edit { it[Keys.WHATSAPP_ALERT_NUMBER] = phone.trim() }
    }
}
