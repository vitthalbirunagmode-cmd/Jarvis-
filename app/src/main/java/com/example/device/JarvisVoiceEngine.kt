package com.example.device

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.local.JarvisLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class VoiceUiState(
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val rmsLevel: Float = 0f,
    val partialText: String = "",
    val statusNote: String = "Tap mic or say \"Hey Jarvis\"",
    val speechAvailable: Boolean = true,
    val ttsReady: Boolean = false
)

class JarvisVoiceEngine(
    private val context: Context,
    private val onTranscriptReady: (String) -> Unit
) {
    private val _state = MutableStateFlow(
        VoiceUiState(speechAvailable = SpeechRecognizer.isRecognitionAvailable(context))
    )
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var currentLanguage: JarvisLanguage = JarvisLanguage.ENGLISH

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                applyTtsLanguage(currentLanguage)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = true)
                    }

                    override fun onDone(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = false)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _state.value = _state.value.copy(isSpeaking = false)
                    }
                })
                _state.value = _state.value.copy(ttsReady = true)
            }
        }
    }

    fun setLanguage(language: JarvisLanguage) {
        currentLanguage = language
        applyTtsLanguage(language)
    }

    private fun applyTtsLanguage(language: JarvisLanguage) {
        val locale = Locale.forLanguageTag(language.localeTag)
        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.setLanguage(Locale.ENGLISH)
        }
    }

    fun startListening(language: JarvisLanguage) {
        currentLanguage = language
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = _state.value.copy(
                speechAvailable = false,
                isListening = false,
                statusNote = "Speech recognition service unavailable on this device. You can type commands anytime."
            )
            return
        }

        stopSpeaking()
        destroyRecognizer()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = _state.value.copy(
                    isListening = true,
                    partialText = "",
                    statusNote = "Listening in ${language.displayName}..."
                )
            }

            override fun onBeginningOfSpeech() {
                _state.value = _state.value.copy(statusNote = "Voice detected...")
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _state.value = _state.value.copy(rmsLevel = normalized)
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                _state.value = _state.value.copy(
                    isListening = false,
                    rmsLevel = 0f,
                    statusNote = "Processing command..."
                )
            }

            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Tap mic to try again."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission required."
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                    else -> "Voice input paused (code $error)."
                }
                _state.value = _state.value.copy(
                    isListening = false,
                    rmsLevel = 0f,
                    statusNote = msg
                )
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull().orEmpty().trim()
                _state.value = _state.value.copy(
                    isListening = false,
                    rmsLevel = 0f,
                    partialText = transcript,
                    statusNote = if (transcript.isNotEmpty()) "Command captured" else "Tap mic or say \"Hey Jarvis\""
                )
                if (transcript.isNotEmpty()) {
                    onTranscriptReady(transcript)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) {
                    _state.value = _state.value.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _state.value = _state.value.copy(
            isListening = false,
            rmsLevel = 0f,
            statusNote = "Tap mic or say \"Hey Jarvis\""
        )
    }

    fun speak(text: String, language: JarvisLanguage = currentLanguage) {
        if (!_state.value.ttsReady) return
        applyTtsLanguage(language)
        // Strip bracketed sample tag for cleaner spoken output
        val cleanText = text
            .replace(Regex("\\[.*?\\]"), "")
            .replace("```kotlin", "")
            .replace("```", "")
            .trim()
            .take(550)
        if (cleanText.isNotEmpty()) {
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _state.value = _state.value.copy(isSpeaking = false)
    }

    private fun destroyRecognizer() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    fun release() {
        destroyRecognizer()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
