package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.MessageAuthor
import com.example.data.model.MessageType
import com.example.data.model.SystemDiagnostic
import com.example.engine.AiEngine
import com.example.engine.OfflineTaskExecutor
import com.example.engine.TtsManager
import com.example.engine.WakeWordManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val aiEngine = AiEngine(application.applicationContext)
    private val offlineExecutor = OfflineTaskExecutor(application.applicationContext)
    val ttsManager = TtsManager(application.applicationContext)

    val wakeWordManager = WakeWordManager { command ->
        sendMessage(command)
    }

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _diagnostic = MutableStateFlow(SystemDiagnostic())
    val diagnostic: StateFlow<SystemDiagnostic> = _diagnostic.asStateFlow()

    private val _currentScreen = MutableStateFlow("chat")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _previewSnippet = MutableStateFlow("")
    val previewSnippet: StateFlow<String> = _previewSnippet.asStateFlow()

    private val _previewLanguage = MutableStateFlow("html")
    val previewLanguage: StateFlow<String> = _previewLanguage.asStateFlow()

    private val _detailImageUrl = MutableStateFlow("")
    val detailImageUrl: StateFlow<String> = _detailImageUrl.asStateFlow()

    private val _detailImagePrompt = MutableStateFlow("")
    val detailImagePrompt: StateFlow<String> = _detailImagePrompt.asStateFlow()

    private val _detailImageFilter = MutableStateFlow("Cyberpunk")
    val detailImageFilter: StateFlow<String> = _detailImageFilter.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isStrictOffline = MutableStateFlow(false)
    val isStrictOffline: StateFlow<Boolean> = _isStrictOffline.asStateFlow()

    private val _voicePitch = MutableStateFlow(1.0f)
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _autoSpeak = MutableStateFlow(true)
    val autoSpeak: StateFlow<Boolean> = _autoSpeak.asStateFlow()

    private val _languagePack = MutableStateFlow("en_US")
    val languagePack: StateFlow<String> = _languagePack.asStateFlow()

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    init {
        // Initial welcome message from JARVIS
        val welcomeMsg = ChatMessage(
            author = MessageAuthor.JARVIS,
            text = "⚡ **JARVIS Arc Reactor System Initialized**\n\nI am online and ready to assist you. Ask me to:\n• **Build Apps & Run Code**: 'Build a calculator app', 'Make a game'\n• **Control Device & Specs**: 'Check battery', 'Open wifi settings'\n• **AI Image Generation**: 'Draw a cyberpunk city'\n• **Voice Commands**: Tap the microphone button below!",
            messageType = MessageType.TEXT
        )
        _messages.value = listOf(welcomeMsg)
        refreshDiagnostics()
    }

    fun refreshDiagnostics() {
        _diagnostic.value = offlineExecutor.getDiagnosticInfo()
    }

    fun sendMessage(promptText: String) {
        if (promptText.isBlank()) return

        val userMsg = ChatMessage(author = MessageAuthor.USER, text = promptText)
        _messages.value = _messages.value + userMsg

        viewModelScope.launch {
            val responseMsg = aiEngine.processUserPrompt(promptText)
            _messages.value = _messages.value + responseMsg

            if (_autoSpeak.value) {
                _isSpeaking.value = true
                ttsManager.speak(responseMsg.text)
            }
            refreshDiagnostics()
        }
    }

    fun speakText(text: String) {
        _isSpeaking.value = true
        ttsManager.speak(text)
    }

    fun openCodePreview(snippet: String, language: String) {
        _previewSnippet.value = snippet
        _previewLanguage.value = language
        _currentScreen.value = "preview"
    }

    fun openImageDetail(url: String, prompt: String, filter: String) {
        _detailImageUrl.value = url
        _detailImagePrompt.value = prompt
        _detailImageFilter.value = filter
        _currentScreen.value = "image"
    }

    fun navigateToScreen(screen: String) {
        _currentScreen.value = screen
    }

    fun updateStrictOfflineMode(offline: Boolean) {
        _isStrictOffline.value = offline
        aiEngine.isStrictOffline = offline
    }

    fun updateVoicePitch(pitch: Float) {
        _voicePitch.value = pitch
        ttsManager.pitch = pitch
    }

    fun updateSpeechRate(rate: Float) {
        _speechRate.value = rate
        ttsManager.speechRate = rate
    }

    fun updateAutoSpeak(auto: Boolean) {
        _autoSpeak.value = auto
        ttsManager.autoSpeakEnabled = auto
    }

    fun setLanguagePack(code: String) {
        _languagePack.value = code
        ttsManager.setLanguagePack(code)
    }

    fun updateApiKey(key: String) {
        _apiKey.value = key
        aiEngine.userApiKey = key
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
