package com.example.device

import android.provider.Settings

sealed interface JarvisIntentAction {
    data object WakeGreetingOnly : JarvisIntentAction
    data class OpenApp(val appName: String, val targetKey: String) : JarvisIntentAction
    data class OpenSettings(val label: String, val settingsAction: String) : JarvisIntentAction
    data class MakePhoneCall(val phoneNumber: String) : JarvisIntentAction
    data class SendSms(val phoneNumber: String, val message: String) : JarvisIntentAction
    data class SetAlarm(val hour: Int, val minute: Int, val label: String) : JarvisIntentAction
    data class AddReminder(val title: String) : JarvisIntentAction
    data object CheckBattery : JarvisIntentAction
    data object CheckDateTime : JarvisIntentAction
    data object CheckWeather : JarvisIntentAction
    data class WebSearch(val query: String) : JarvisIntentAction
    data class AskAi(val prompt: String) : JarvisIntentAction
}

object VoiceCommandParser {

    fun parse(rawInput: String): JarvisIntentAction {
        var text = rawInput.trim()
        val wakeRegex = Regex("^(hey\\s+jarvis|hi\\s+jarvis|ok\\s+jarvis|jarvis|हे\\s*जार्विस|हाय\\s*जार्विस|जार्विस)[,:\\s]*", RegexOption.IGNORE_CASE)
        val hadWakeWord = wakeRegex.containsMatchIn(text)
        text = text.replace(wakeRegex, "").trim()

        if (text.isBlank() && hadWakeWord) {
            return JarvisIntentAction.WakeGreetingOnly
        }

        val lower = text.lowercase()

        // Open apps
        if (lower.contains("open youtube") || lower.contains("launch youtube") || lower.contains("यूट्यूब") || lower.contains("युट्युब")) {
            return JarvisIntentAction.OpenApp("YouTube", "youtube")
        }
        if (lower.contains("open chrome") || lower.contains("launch chrome") || lower.contains("क्रोम")) {
            return JarvisIntentAction.OpenApp("Google Chrome", "chrome")
        }
        if (lower.contains("open camera") || lower.contains("launch camera") || lower.contains("कॅमेरा") || lower.contains("कैमरा")) {
            return JarvisIntentAction.OpenApp("Camera", "camera")
        }
        if (lower.contains("wifi settings") || lower.contains("wi-fi")) {
            return JarvisIntentAction.OpenSettings("Wi-Fi Settings", Settings.ACTION_WIFI_SETTINGS)
        }
        if (lower.contains("bluetooth")) {
            return JarvisIntentAction.OpenSettings("Bluetooth Settings", Settings.ACTION_BLUETOOTH_SETTINGS)
        }
        if (lower.contains("open settings") || lower.contains("phone settings") || lower.contains("सेटिंग्स") || lower.contains("सेटिंग")) {
            return JarvisIntentAction.OpenSettings("Device Settings", Settings.ACTION_SETTINGS)
        }

        // Phone call
        if (lower.startsWith("call ") || lower.contains("make a call") || lower.contains("phone call") || lower.contains("कॉल करा") || lower.contains("कॉल करो")) {
            val digits = Regex("[+\\d][\\d\\s-]{4,}").find(text)?.value?.replace("\\s|-".toRegex(), "") ?: ""
            return JarvisIntentAction.MakePhoneCall(digits)
        }

        // Send SMS
        if (lower.startsWith("send sms") || lower.startsWith("sms ") || lower.startsWith("text ") || lower.contains("मेसेज") || lower.contains("मैसेज")) {
            val digits = Regex("[+\\d][\\d\\s-]{4,}").find(text)?.value?.replace("\\s|-".toRegex(), "") ?: ""
            val msgMatch = Regex("(?:saying|message|text|:)\\s+(.+)$", RegexOption.IGNORE_CASE).find(text)
            val msg = msgMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
            return JarvisIntentAction.SendSms(digits, msg)
        }

        // Set Alarm
        if (lower.contains("alarm") || lower.contains("अलार्म")) {
            val timeMatch = Regex("(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?", RegexOption.IGNORE_CASE).find(lower)
            var hour = timeMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 7
            val minute = timeMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
            val amPm = timeMatch?.groupValues?.getOrNull(3)?.lowercase().orEmpty()
            if (amPm == "pm" && hour < 12) hour += 12
            if (amPm == "am" && hour == 12) hour = 0
            return JarvisIntentAction.SetAlarm(hour.coerceIn(0, 23), minute.coerceIn(0, 59), "JARVIS Alarm")
        }

        // Reminder
        if (lower.startsWith("remind me") || lower.contains("add reminder") || lower.contains("रिमाइंडर")) {
            val reminderText = text
                .replace(Regex("^(remind me to|remind me|add reminder|रिमाइंडर)\\s*", RegexOption.IGNORE_CASE), "")
                .trim()
                .ifBlank { "Check scheduled task" }
            return JarvisIntentAction.AddReminder(reminderText)
        }

        // System info
        if (lower.contains("battery") || lower.contains("बॅटरी") || lower.contains("बैटरी")) {
            return JarvisIntentAction.CheckBattery
        }
        if (lower.contains("what time") || lower.contains("current time") || lower.contains("date") || lower.contains("वेळ") || lower.contains("समय") || lower.contains("तारीख")) {
            return JarvisIntentAction.CheckDateTime
        }
        if (lower.contains("weather") || lower.contains("temperature") || lower.contains("हवामान") || lower.contains("मौसम")) {
            return JarvisIntentAction.CheckWeather
        }

        // Web search
        if (lower.startsWith("search ") || lower.startsWith("google ") || lower.contains("search web for")) {
            val query = text.replace(Regex("^(search web for|search for|search|google)\\s*", RegexOption.IGNORE_CASE), "").trim()
            if (query.isNotBlank()) return JarvisIntentAction.WebSearch(query)
        }

        return JarvisIntentAction.AskAi(text)
    }
}
