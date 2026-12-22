package com.example.ui

import android.app.Application
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiReplyResult
import com.example.data.ai.AssistantMode
import com.example.data.ai.FacebookCreatorPackage
import com.example.data.ai.ImageLabPreviewResult
import com.example.data.ai.JarvisAiRepository
import com.example.data.ai.PlaceholderJarvisAiRepository
import com.example.data.ai.YoutubeCreatorPackage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CreatorDraftEntity
import com.example.data.local.JarvisDatabase
import com.example.data.local.JarvisLanguage
import com.example.data.local.JarvisLocalRepository
import com.example.data.local.JarvisPreferences
import com.example.data.local.ReminderEntity
import com.example.data.local.SecuritySettings
import com.example.data.weather.CityCoordinate
import com.example.data.weather.WeatherRepository
import com.example.data.weather.WeatherSnapshot
import com.example.device.BatteryTelemetry
import com.example.device.DeviceAssistantHelper
import com.example.device.DocumentReadResult
import com.example.device.JarvisIntentAction
import com.example.device.JarvisVoiceEngine
import com.example.device.VoiceCommandParser
import com.example.device.VoiceUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val snapshot: WeatherSnapshot) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

sealed interface PendingConfirmation {
    data class Call(val phoneNumber: String) : PendingConfirmation
    data class Sms(val phoneNumber: String, val message: String) : PendingConfirmation
    data class OpenApp(val appName: String, val targetKey: String) : PendingConfirmation
    data class OpenSettings(val label: String, val action: String) : PendingConfirmation
    data class SetAlarm(val hour: Int, val minute: Int, val label: String) : PendingConfirmation
    data class DeleteReminder(val id: Long, val title: String) : PendingConfirmation
    data object ClearChat : PendingConfirmation
}

class JarvisViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: JarvisAiRepository = PlaceholderJarvisAiRepository()
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferences = JarvisPreferences(appContext)
    private val localRepository = JarvisLocalRepository(
        JarvisDatabase.getInstance(appContext).jarvisDao()
    )

    val isLiveGeminiEnabled: Boolean = aiRepository.isLiveGeminiEnabled

    val securitySettings: StateFlow<SecuritySettings> = preferences.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SecuritySettings()
    )

    val messages: StateFlow<List<ChatMessageEntity>> = localRepository.messages.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val reminders: StateFlow<List<ReminderEntity>> = localRepository.reminders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val drafts: StateFlow<List<CreatorDraftEntity>> = localRepository.drafts.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val voiceEngine = JarvisVoiceEngine(appContext) { transcript ->
        handleUserInput(transcript, speakReplyOverride = true)
    }
    val voiceState: StateFlow<VoiceUiState> = voiceEngine.state

    private val _battery = MutableStateFlow(DeviceAssistantHelper.getBatteryTelemetry(appContext))
    val battery: StateFlow<BatteryTelemetry> = _battery.asStateFlow()

    private val _networkOnline = MutableStateFlow(DeviceAssistantHelper.isNetworkOnline(appContext))
    val networkOnline: StateFlow<Boolean> = _networkOnline.asStateFlow()

    private val _clockTime = MutableStateFlow(DeviceAssistantHelper.getFormattedDateTime().first)
    val clockTime: StateFlow<String> = _clockTime.asStateFlow()

    private val _clockDate = MutableStateFlow(DeviceAssistantHelper.getFormattedDateTime().second)
    val clockDate: StateFlow<String> = _clockDate.asStateFlow()

    private val _selectedCity = MutableStateFlow(WeatherRepository.presetCities.first())
    val selectedCity: StateFlow<CityCoordinate> = _selectedCity.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _assistantMode = MutableStateFlow(AssistantMode.GENERAL)
    val assistantMode: StateFlow<AssistantMode> = _assistantMode.asStateFlow()

    private val _isGeneratingChat = MutableStateFlow(false)
    val isGeneratingChat: StateFlow<Boolean> = _isGeneratingChat.asStateFlow()

    private val _attachedDoc = MutableStateFlow<DocumentReadResult?>(null)
    val attachedDoc: StateFlow<DocumentReadResult?> = _attachedDoc.asStateFlow()

    private val _lastHudResponse = MutableStateFlow(
        "JARVIS systems online. Tap the central mic or say \"Hey Jarvis\" to begin."
    )
    val lastHudResponse: StateFlow<String> = _lastHudResponse.asStateFlow()

    private val _hudToast = MutableStateFlow<String?>(null)
    val hudToast: StateFlow<String?> = _hudToast.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _youtubePackage = MutableStateFlow<YoutubeCreatorPackage?>(null)
    val youtubePackage: StateFlow<YoutubeCreatorPackage?> = _youtubePackage.asStateFlow()

    private val _isGeneratingYoutube = MutableStateFlow(false)
    val isGeneratingYoutube: StateFlow<Boolean> = _isGeneratingYoutube.asStateFlow()

    private val _youtubeAuthorized = MutableStateFlow(false)
    val youtubeAuthorized: StateFlow<Boolean> = _youtubeAuthorized.asStateFlow()

    private val _youtubeAnalyticsSummary = MutableStateFlow<String?>(null)
    val youtubeAnalyticsSummary: StateFlow<String?> = _youtubeAnalyticsSummary.asStateFlow()

    private val _facebookPackage = MutableStateFlow<FacebookCreatorPackage?>(null)
    val facebookPackage: StateFlow<FacebookCreatorPackage?> = _facebookPackage.asStateFlow()

    private val _isGeneratingFacebook = MutableStateFlow(false)
    val isGeneratingFacebook: StateFlow<Boolean> = _isGeneratingFacebook.asStateFlow()

    private val _codingReply = MutableStateFlow<AiReplyResult?>(null)
    val codingReply: StateFlow<AiReplyResult?> = _codingReply.asStateFlow()

    private val _isGeneratingCode = MutableStateFlow(false)
    val isGeneratingCode: StateFlow<Boolean> = _isGeneratingCode.asStateFlow()

    private val _imagePreview = MutableStateFlow<ImageLabPreviewResult?>(null)
    val imagePreview: StateFlow<ImageLabPreviewResult?> = _imagePreview.asStateFlow()

    private val _isGeneratingImage = MutableStateFlow(false)
    val isGeneratingImage: StateFlow<Boolean> = _isGeneratingImage.asStateFlow()

    init {
        startTelemetryTicker()
        refreshWeatherForCity(_selectedCity.value)
        seedInitialGreetingIfEmpty()
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            var tick = 0
            while (isActive) {
                val (time, date) = DeviceAssistantHelper.getFormattedDateTime()
                _clockTime.value = time
                _clockDate.value = date
                if (tick % 10 == 0) {
                    _battery.value = DeviceAssistantHelper.getBatteryTelemetry(appContext)
                    _networkOnline.value = DeviceAssistantHelper.isNetworkOnline(appContext)
                }
                tick++
                delay(1000L)
            }
        }
    }

    private fun seedInitialGreetingIfEmpty() {
        viewModelScope.launch {
            val current = localRepository.messages.first()
            if (current.isEmpty()) {
                localRepository.saveMessage(
                    ChatMessageEntity(
                        role = "jarvis",
                        content = "Hello! I am JARVIS, your futuristic AI & Android mobile assistant. Ask questions in English, हिंदी, or मराठी, or give voice commands like \"Hey Jarvis, open YouTube\".",
                        languageCode = "en",
                        mode = AssistantMode.GENERAL.name,
                        isSampleAi = false
                    )
                )
            }
        }
    }

    fun clearToast() {
        _hudToast.value = null
    }

    fun setLanguage(language: JarvisLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(language)
            voiceEngine.setLanguage(language)
            _hudToast.value = "Language switched to ${language.displayName} (${language.nativeLabel})"
        }
    }

    fun setAssistantMode(mode: AssistantMode) {
        _assistantMode.value = mode
    }

    fun toggleVoiceReplies(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setVoiceReplies(enabled)
            if (!enabled) voiceEngine.stopSpeaking()
        }
    }

    fun toggleWakeWord(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setWakeWordListening(enabled)
            if (enabled) {
                startVoiceListening()
            } else {
                voiceEngine.stopListening()
            }
        }
    }

    fun updateSecurityFlag(
        confirmCall: Boolean? = null,
        confirmSms: Boolean? = null,
        confirmOpenApp: Boolean? = null,
        confirmDelete: Boolean? = null
    ) {
        viewModelScope.launch {
            confirmCall?.let { preferences.setConfirmCall(it) }
            confirmSms?.let { preferences.setConfirmSms(it) }
            confirmOpenApp?.let { preferences.setConfirmOpenApp(it) }
            confirmDelete?.let { preferences.setConfirmDelete(it) }
        }
    }

    fun startVoiceListening() {
        val lang = securitySettings.value.selectedLanguage
        voiceEngine.startListening(lang)
    }

    fun stopVoiceListening() {
        voiceEngine.stopListening()
    }

    fun speakText(text: String) {
        voiceEngine.speak(text, securitySettings.value.selectedLanguage)
    }

    fun stopSpeaking() {
        voiceEngine.stopSpeaking()
    }

    fun handleUserInput(input: String, speakReplyOverride: Boolean = false) {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return

        val currentSettings = securitySettings.value
        val shouldSpeak = speakReplyOverride || currentSettings.voiceRepliesEnabled

        viewModelScope.launch {
            val action = VoiceCommandParser.parse(trimmed)
            localRepository.saveMessage(
                ChatMessageEntity(
                    role = "user",
                    content = trimmed,
                    languageCode = currentSettings.selectedLanguage.code,
                    mode = _assistantMode.value.name,
                    isSampleAi = false
                )
            )

            when (action) {
                is JarvisIntentAction.WakeGreetingOnly -> {
                    val reply = when (currentSettings.selectedLanguage) {
                        JarvisLanguage.MARATHI -> "होय, मी JARVIS आहे. मी तुमची काय मदत करू शकतो?"
                        JarvisLanguage.HINDI -> "जी हाँ, मैं JARVIS हूँ। बताइए मैं आपकी क्या मदद कर सकता हूँ?"
                        JarvisLanguage.ENGLISH -> "At your service. How can I assist you?"
                    }
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.OpenApp -> {
                    requestOpenApp(action.appName, action.targetKey)
                    val reply = "Preparing to open ${action.appName}."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.OpenSettings -> {
                    requestOpenSettings(action.label, action.settingsAction)
                    val reply = "Preparing to open ${action.label}."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.MakePhoneCall -> {
                    requestCall(action.phoneNumber)
                    val reply = "Confirmation required before opening the phone dialer."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.SendSms -> {
                    requestSms(action.phoneNumber, action.message)
                    val reply = "Confirmation required before drafting your SMS message."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.SetAlarm -> {
                    requestSetAlarm(action.hour, action.minute, action.label)
                    val reply = "Alarm staged for %02d:%02d. Please confirm.".format(action.hour, action.minute)
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.AddReminder -> {
                    localRepository.addReminder(action.title, "Today", "Voice Task")
                    val reply = "Added reminder: \"${action.title}\"."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.CheckBattery -> {
                    val b = DeviceAssistantHelper.getBatteryTelemetry(appContext)
                    _battery.value = b
                    val reply = "Battery level is ${b.percentage}% (${b.statusLabel})."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.CheckDateTime -> {
                    val (t, d) = DeviceAssistantHelper.getFormattedDateTime()
                    val reply = "The current time is $t on $d."
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.CheckWeather -> {
                    val snap = (_weatherState.value as? WeatherUiState.Success)?.snapshot
                    val reply = if (snap != null) {
                        "Current weather in ${snap.locationLabel}: ${snap.temperatureC}°C, ${snap.conditionText}, humidity ${snap.humidityPercent}%."
                    } else {
                        "Refreshing weather telemetry for ${_selectedCity.value.name}."
                    }
                    recordJarvisReply(reply, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.WebSearch -> {
                    val status = DeviceAssistantHelper.launchWebSearch(appContext, action.query)
                    recordJarvisReply(status, isSample = false, speak = shouldSpeak, lang = currentSettings.selectedLanguage)
                }

                is JarvisIntentAction.AskAi -> {
                    _isGeneratingChat.value = true
                    try {
                        val result = aiRepository.generateChatReply(
                            prompt = action.prompt,
                            history = messages.value.takeLast(12),
                            language = currentSettings.selectedLanguage,
                            mode = _assistantMode.value,
                            documentContext = _attachedDoc.value?.previewText
                        )
                        recordJarvisReply(
                            text = result.text,
                            isSample = result.isSamplePreview,
                            speak = shouldSpeak,
                            lang = result.detectedLanguage
                        )
                    } finally {
                        _isGeneratingChat.value = false
                    }
                }
            }
        }
    }

    private suspend fun recordJarvisReply(
        text: String,
        isSample: Boolean,
        speak: Boolean,
        lang: JarvisLanguage
    ) {
        _lastHudResponse.value = text
        localRepository.saveMessage(
            ChatMessageEntity(
                role = "jarvis",
                content = text,
                languageCode = lang.code,
                mode = _assistantMode.value.name,
                isSampleAi = isSample
            )
        )
        if (speak) {
            voiceEngine.speak(text, lang)
        }
    }

    fun requestOpenApp(appName: String, targetKey: String) {
        if (securitySettings.value.confirmBeforeOpenApp) {
            _pendingConfirmation.value = PendingConfirmation.OpenApp(appName, targetKey)
        } else {
            executeOpenApp(targetKey)
        }
    }

    fun requestOpenSettings(label: String, action: String = Settings.ACTION_SETTINGS) {
        if (securitySettings.value.confirmBeforeOpenApp) {
            _pendingConfirmation.value = PendingConfirmation.OpenSettings(label, action)
        } else {
            _hudToast.value = DeviceAssistantHelper.openDeviceSettings(appContext, action)
        }
    }

    fun requestCall(phoneNumber: String) {
        // Sensitive action: always confirm if setting enabled or number missing
        if (securitySettings.value.confirmBeforeCall || phoneNumber.isBlank()) {
            _pendingConfirmation.value = PendingConfirmation.Call(phoneNumber)
        } else {
            _hudToast.value = DeviceAssistantHelper.launchDialer(appContext, phoneNumber)
        }
    }

    fun requestSms(phoneNumber: String, message: String) {
        if (securitySettings.value.confirmBeforeSms || phoneNumber.isBlank()) {
            _pendingConfirmation.value = PendingConfirmation.Sms(phoneNumber, message)
        } else {
            _hudToast.value = DeviceAssistantHelper.launchSmsComposer(appContext, phoneNumber, message)
        }
    }

    fun requestSetAlarm(hour: Int, minute: Int, label: String) {
        _pendingConfirmation.value = PendingConfirmation.SetAlarm(hour, minute, label)
    }

    fun requestDeleteReminder(reminder: ReminderEntity) {
        if (securitySettings.value.confirmBeforeDelete) {
            _pendingConfirmation.value = PendingConfirmation.DeleteReminder(reminder.id, reminder.title)
        } else {
            viewModelScope.launch {
                localRepository.deleteReminder(reminder.id)
                _hudToast.value = "Reminder deleted."
            }
        }
    }

    fun requestClearChat() {
        if (securitySettings.value.confirmBeforeDelete) {
            _pendingConfirmation.value = PendingConfirmation.ClearChat
        } else {
            viewModelScope.launch {
                localRepository.clearConversation()
                seedInitialGreetingIfEmpty()
            }
        }
    }

    fun dismissConfirmation() {
        _pendingConfirmation.value = null
    }

    fun confirmPendingAction(editedPhone: String = "", editedMessage: String = "") {
        val current = _pendingConfirmation.value ?: return
        _pendingConfirmation.value = null
        when (current) {
            is PendingConfirmation.Call -> {
                val number = editedPhone.ifBlank { current.phoneNumber }
                _hudToast.value = DeviceAssistantHelper.launchDialer(appContext, number)
            }
            is PendingConfirmation.Sms -> {
                val number = editedPhone.ifBlank { current.phoneNumber }
                val body = editedMessage.ifBlank { current.message }
                _hudToast.value = DeviceAssistantHelper.launchSmsComposer(appContext, number, body)
            }
            is PendingConfirmation.OpenApp -> executeOpenApp(current.targetKey)
            is PendingConfirmation.OpenSettings -> {
                _hudToast.value = DeviceAssistantHelper.openDeviceSettings(appContext, current.action)
            }
            is PendingConfirmation.SetAlarm -> {
                _hudToast.value = DeviceAssistantHelper.setNativeAlarm(
                    appContext, current.hour, current.minute, current.label
                )
            }
            is PendingConfirmation.DeleteReminder -> {
                viewModelScope.launch {
                    localRepository.deleteReminder(current.id)
                    _hudToast.value = "Deleted \"${current.title}\"."
                }
            }
            is PendingConfirmation.ClearChat -> {
                viewModelScope.launch {
                    localRepository.clearConversation()
                    seedInitialGreetingIfEmpty()
                    _hudToast.value = "Conversation history cleared."
                }
            }
        }
    }

    private fun executeOpenApp(targetKey: String) {
        _hudToast.value = when (targetKey) {
            "youtube" -> DeviceAssistantHelper.openYouTube(appContext)
            "chrome" -> DeviceAssistantHelper.openChrome(appContext)
            "camera" -> DeviceAssistantHelper.openCamera(appContext)
            else -> DeviceAssistantHelper.openDeviceSettings(appContext)
        }
    }

    fun addReminder(title: String, timeLabel: String, category: String = "Personal") {
        if (title.isBlank()) return
        viewModelScope.launch {
            localRepository.addReminder(title, timeLabel.ifBlank { "Anytime" }, category)
            _hudToast.value = "Reminder saved."
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            localRepository.toggleReminder(reminder.id, !reminder.isCompleted)
        }
    }

    fun refreshWeatherForCity(city: CityCoordinate) {
        _selectedCity.value = city
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val res = WeatherRepository.fetchWeather(city.name, city.latitude, city.longitude)
            _weatherState.value = res.fold(
                onSuccess = { WeatherUiState.Success(it) },
                onFailure = { WeatherUiState.Error(it.localizedMessage ?: "Unable to fetch weather.") }
            )
        }
    }

    fun refreshWeatherUsingDeviceLocation() {
        val coords = DeviceAssistantHelper.getCoarseLocationOrNull(appContext)
        if (coords == null) {
            _hudToast.value = "Location unavailable on device. Showing ${_selectedCity.value.name}."
            refreshWeatherForCity(_selectedCity.value)
            return
        }
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            val res = WeatherRepository.fetchWeather("Current Location", coords.first, coords.second)
            _weatherState.value = res.fold(
                onSuccess = { WeatherUiState.Success(it) },
                onFailure = { WeatherUiState.Error(it.localizedMessage ?: "Unable to fetch local weather.") }
            )
        }
    }

    fun attachDocument(uri: Uri) {
        viewModelScope.launch {
            val doc = DeviceAssistantHelper.readDocumentPreview(appContext, uri)
            _attachedDoc.value = doc
            _hudToast.value = "Loaded \"${doc.fileName}\""
        }
    }

    fun clearAttachedDocument() {
        _attachedDoc.value = null
    }

    fun analyzeAttachedDocument(question: String) {
        val doc = _attachedDoc.value ?: return
        val lang = securitySettings.value.selectedLanguage
        viewModelScope.launch {
            _isGeneratingChat.value = true
            try {
                val res = aiRepository.analyzeDocument(
                    fileName = doc.fileName,
                    contentPreview = doc.previewText,
                    question = question.ifBlank { "Summarize this document" },
                    language = lang
                )
                recordJarvisReply(res.text, isSample = res.isSamplePreview, speak = false, lang = lang)
                _hudToast.value = "Document analysis ready in Chat."
            } finally {
                _isGeneratingChat.value = false
            }
        }
    }

    fun runWebSearch(query: String) {
        _hudToast.value = DeviceAssistantHelper.launchWebSearch(appContext, query)
    }

    fun generateYoutubeContent(topic: String) {
        val lang = securitySettings.value.selectedLanguage
        viewModelScope.launch {
            _isGeneratingYoutube.value = true
            try {
                _youtubePackage.value = aiRepository.generateYoutubePackage(topic, lang)
            } finally {
                _isGeneratingYoutube.value = false
            }
        }
    }

    fun saveYoutubeDraft(topic: String, pkg: YoutubeCreatorPackage) {
        viewModelScope.launch {
            localRepository.saveDraft(
                CreatorDraftEntity(
                    platform = "youtube",
                    topic = topic,
                    title = pkg.titles.firstOrNull().orEmpty(),
                    content = pkg.description,
                    hashtags = pkg.hashtags.joinToString(" "),
                    languageCode = securitySettings.value.selectedLanguage.code
                )
            )
            _hudToast.value = "YouTube draft saved locally."
        }
    }

    fun authorizeYoutubeMetrics(views30d: String, watchHours: String, subsDelta: String) {
        val views = views30d.toLongOrNull() ?: 0L
        val hours = watchHours.toDoubleOrNull() ?: 0.0
        val subs = subsDelta.toIntOrNull() ?: 0
        _youtubeAuthorized.value = true
        val retentionSignal = if (views > 0) String.format("%.1f min avg view", (hours * 60.0) / views) else "N/A"
        _youtubeAnalyticsSummary.value = buildString {
            append("Authorized Channel Snapshot\n")
            append("• 30-Day Views: $views\n")
            append("• Watch Time: $hours hrs ($retentionSignal)\n")
            append("• Subscriber Delta: +$subs\n")
            append("• JARVIS Tip: Double down on your top-performing tutorial format and pin a call-to-action comment.")
        }
    }

    fun generateFacebookContent(topic: String, tone: String) {
        val lang = securitySettings.value.selectedLanguage
        viewModelScope.launch {
            _isGeneratingFacebook.value = true
            try {
                _facebookPackage.value = aiRepository.generateFacebookPackage(topic, tone, lang)
            } finally {
                _isGeneratingFacebook.value = false
            }
        }
    }

    fun saveFacebookDraft(topic: String, pkg: FacebookCreatorPackage) {
        viewModelScope.launch {
            localRepository.saveDraft(
                CreatorDraftEntity(
                    platform = "facebook",
                    topic = topic,
                    title = pkg.caption,
                    content = pkg.postText,
                    hashtags = pkg.hashtags.joinToString(" "),
                    languageCode = securitySettings.value.selectedLanguage.code
                )
            )
            _hudToast.value = "Facebook post draft saved locally."
        }
    }

    fun deleteDraft(id: Long) {
        viewModelScope.launch {
            localRepository.deleteDraft(id)
            _hudToast.value = "Draft deleted."
        }
    }

    fun shareCreatorText(title: String, text: String) {
        _hudToast.value = DeviceAssistantHelper.shareText(appContext, title, text)
    }

    fun runCodingAssistant(programmingLanguage: String, prompt: String) {
        if (prompt.isBlank()) return
        val lang = securitySettings.value.selectedLanguage
        viewModelScope.launch {
            _isGeneratingCode.value = true
            try {
                _codingReply.value = aiRepository.generateCodeAssistance(programmingLanguage, prompt, lang)
            } finally {
                _isGeneratingCode.value = false
            }
        }
    }

    fun previewImageGeneration(prompt: String, style: String) {
        viewModelScope.launch {
            _isGeneratingImage.value = true
            try {
                _imagePreview.value = aiRepository.previewImageRequest(prompt, style)
            } finally {
                _isGeneratingImage.value = false
            }
        }
    }

    fun openAppPermissionsSettings() {
        _hudToast.value = DeviceAssistantHelper.openAppDetailsSettings(appContext)
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }
}
