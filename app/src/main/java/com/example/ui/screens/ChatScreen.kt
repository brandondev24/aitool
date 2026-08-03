package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.SystemDiagnostic
import com.example.ui.components.ChatMessageItem
import com.example.ui.components.HudQuickWidgets
import com.example.ui.components.VoiceWaveform
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    diagnostic: SystemDiagnostic,
    isSpeaking: Boolean,
    isStrictOffline: Boolean,
    onSendMessage: (String) -> Unit,
    onSpeakClick: (String) -> Unit,
    onRunCodePreview: (String, String) -> Unit,
    onExpandImage: (String, String, String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    // Speech-To-Text activity launcher
    val sttLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrEmpty()) {
                onSendMessage(spokenText)
            }
        }
    }

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSpaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.jarvis_arc_reactor),
                            contentDescription = "JARVIS Logo",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("JARVIS AI", color = ArcCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (isStrictOffline) "⚡ Offline Mode Active" else "🌐 Hybrid Cloud/Local Engine",
                                color = if (isStrictOffline) NeonGold else NeonGreen,
                                fontSize = 10.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = ArcCyan
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CyberCardBackground)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive HUD Dashboard Widgets
            HudQuickWidgets(
                diagnostic = diagnostic,
                onWidgetClick = { prompt -> onSendMessage(prompt) }
            )

            // Animated Voice Waveform when speaking
            AnimatedVisibility(visible = isSpeaking) {
                VoiceWaveform(isSpeaking = true, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            }

            // Chat Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatMessageItem(
                        message = msg,
                        onSpeakClick = onSpeakClick,
                        onRunCodePreview = onRunCodePreview,
                        onExpandImage = onExpandImage
                    )
                }
            }

            // Quick Action Suggestion Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                val chips = listOf(
                    "📱 Battery Diagnostics" to "Check battery diagnostics",
                    "🚀 Build Calculator App" to "Build a web calculator app",
                    "🎮 Build Arcade Game" to "Build an arcade game app",
                    "🎨 Draw Cyberpunk City" to "Draw a cyberpunk city",
                    "⏱️ Set 5 Min Timer" to "Set timer for 5 minutes",
                    "⚙️ Open Wi-Fi Settings" to "Open wifi settings",
                    "📷 Open Camera" to "Open camera"
                )
                items(chips) { (label, actionPrompt) ->
                    SuggestionChip(
                        onClick = { onSendMessage(actionPrompt) },
                        label = { Text(label, color = ArcCyan, fontSize = 12.sp) },
                        border = SuggestionChipDefaults.suggestionChipBorder(
                            borderColor = ArcCyan.copy(alpha = 0.4f),
                            enabled = true
                        ),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = CyberSurfaceGlow
                        )
                    )
                }
            }

            // Bottom Input Bar with Mic STT Button
            Surface(
                color = CyberCardBackground,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // STT Mic Button
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to JARVIS...")
                                }
                                sttLauncher.launch(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Speech recognizer not supported on this device.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .testTag("mic_button")
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CyberSurfaceGlow)
                            .border(1.dp, ArcCyan, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Input",
                            tint = ArcCyan
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Text Input Field
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Ask JARVIS to code, build app, draw...", color = DarkTextSecondary, fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArcCyan,
                            unfocusedBorderColor = CyberCardBorder,
                            focusedTextColor = DarkTextPrimary,
                            unfocusedTextColor = DarkTextPrimary,
                            focusedContainerColor = DeepSpaceBackground,
                            unfocusedContainerColor = DeepSpaceBackground
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Send Button
                    IconButton(
                        onClick = {
                            if (textInput.isNotBlank()) {
                                onSendMessage(textInput)
                                textInput = ""
                            }
                        },
                        modifier = Modifier
                            .testTag("send_button")
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(ArcCyan)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send prompt",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}
