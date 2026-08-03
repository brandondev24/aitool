package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CodePreviewScreen
import com.example.ui.screens.ImageDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DeepSpaceBackground
import com.example.ui.theme.JarvisTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            JarvisTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepSpaceBackground
                ) {
                    val currentScreen by viewModel.currentScreen.collectAsState()
                    val messages by viewModel.messages.collectAsState()
                    val diagnostic by viewModel.diagnostic.collectAsState()
                    val isSpeaking by viewModel.isSpeaking.collectAsState()
                    val isStrictOffline by viewModel.isStrictOffline.collectAsState()

                    val previewSnippet by viewModel.previewSnippet.collectAsState()
                    val previewLanguage by viewModel.previewLanguage.collectAsState()

                    val detailImageUrl by viewModel.detailImageUrl.collectAsState()
                    val detailImagePrompt by viewModel.detailImagePrompt.collectAsState()
                    val detailImageFilter by viewModel.detailImageFilter.collectAsState()

                    val voicePitch by viewModel.voicePitch.collectAsState()
                    val speechRate by viewModel.speechRate.collectAsState()
                    val autoSpeak by viewModel.autoSpeak.collectAsState()
                    val languagePack by viewModel.languagePack.collectAsState()
                    val apiKey by viewModel.apiKey.collectAsState()

                    Crossfade(targetState = currentScreen, label = "screen_nav") { screen ->
                        when (screen) {
                            "preview" -> {
                                CodePreviewScreen(
                                    codeSnippet = previewSnippet,
                                    language = previewLanguage,
                                    onBack = { viewModel.navigateToScreen("chat") }
                                )
                            }
                            "image" -> {
                                ImageDetailScreen(
                                    imageUrl = detailImageUrl,
                                    prompt = detailImagePrompt,
                                    filter = detailImageFilter,
                                    onBack = { viewModel.navigateToScreen("chat") }
                                )
                            }
                            "settings" -> {
                                SettingsScreen(
                                    isStrictOffline = isStrictOffline,
                                    voicePitch = voicePitch,
                                    speechRate = speechRate,
                                    autoSpeak = autoSpeak,
                                    currentLanguagePack = languagePack,
                                    apiKey = apiKey,
                                    onUpdateOfflineMode = { viewModel.updateStrictOfflineMode(it) },
                                    onUpdateVoicePitch = { viewModel.updateVoicePitch(it) },
                                    onUpdateSpeechRate = { viewModel.updateSpeechRate(it) },
                                    onUpdateAutoSpeak = { viewModel.updateAutoSpeak(it) },
                                    onSelectLanguagePack = { viewModel.setLanguagePack(it) },
                                    onUpdateApiKey = { viewModel.updateApiKey(it) },
                                    onBack = { viewModel.navigateToScreen("chat") }
                                )
                            }
                            else -> {
                                ChatScreen(
                                    messages = messages,
                                    diagnostic = diagnostic,
                                    isSpeaking = isSpeaking,
                                    isStrictOffline = isStrictOffline,
                                    onSendMessage = { viewModel.sendMessage(it) },
                                    onSpeakClick = { viewModel.speakText(it) },
                                    onRunCodePreview = { snippet, lang -> viewModel.openCodePreview(snippet, lang) },
                                    onExpandImage = { url, prompt, filter -> viewModel.openImageDetail(url, prompt, filter) },
                                    onOpenSettings = { viewModel.navigateToScreen("settings") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
