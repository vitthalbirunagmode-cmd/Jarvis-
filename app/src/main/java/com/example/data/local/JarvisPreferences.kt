package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "jarvis_security_prefs")

enum class JarvisLanguage(
    val code: String,
    val displayName: String,
    val nativeLabel: String,
    val localeTag: String
) {
    ENGLISH("en", "English", "English", "en-IN"),
    HINDI("hi", "Hindi", "हिंदी", "hi-IN"),
    MARATHI("mr", "Marathi", "मराठी", "mr-IN");

    companion object {
        fun fromCode(code: String): JarvisLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

data class SecuritySettings(
    val confirmBeforeCall: Boolean = true,
    val confirmBeforeSms: Boolean = true,
    val confirmBeforeOpenApp: Boolean = true,
    val confirmBeforeDelete: Boolean = true,
    val voiceRepliesEnabled: Boolean = true,
    val wakeWordListening: Boolean = false,
    val selectedLanguage: JarvisLanguage = JarvisLanguage.ENGLISH
)

class JarvisPreferences(private val context: Context) {
    private object Keys {
        val CONFIRM_CALL = booleanPreferencesKey("confirm_call")
        val CONFIRM_SMS = booleanPreferencesKey("confirm_sms")
        val CONFIRM_OPEN_APP = booleanPreferencesKey("confirm_open_app")
        val CONFIRM_DELETE = booleanPreferencesKey("confirm_delete")
        val VOICE_REPLIES = booleanPreferencesKey("voice_replies")
        val WAKE_WORD = booleanPreferencesKey("wake_word")
        val LANGUAGE = stringPreferencesKey("language_code")
    }

    val settings: Flow<SecuritySettings> = context.dataStore.data.map { prefs ->
        SecuritySettings(
            confirmBeforeCall = prefs[Keys.CONFIRM_CALL] ?: true,
            confirmBeforeSms = prefs[Keys.CONFIRM_SMS] ?: true,
            confirmBeforeOpenApp = prefs[Keys.CONFIRM_OPEN_APP] ?: true,
            confirmBeforeDelete = prefs[Keys.CONFIRM_DELETE] ?: true,
            voiceRepliesEnabled = prefs[Keys.VOICE_REPLIES] ?: true,
            wakeWordListening = prefs[Keys.WAKE_WORD] ?: false,
            selectedLanguage = JarvisLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en")
        )
    }

    suspend fun setConfirmCall(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_CALL] = enabled }
    }

    suspend fun setConfirmSms(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_SMS] = enabled }
    }

    suspend fun setConfirmOpenApp(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_OPEN_APP] = enabled }
    }

    suspend fun setConfirmDelete(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CONFIRM_DELETE] = enabled }
    }

    suspend fun setVoiceReplies(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_REPLIES] = enabled }
    }

    suspend fun setWakeWordListening(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WAKE_WORD] = enabled }
    }

    suspend fun setLanguage(language: JarvisLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }
}
