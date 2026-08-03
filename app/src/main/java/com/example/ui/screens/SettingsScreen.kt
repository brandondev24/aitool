package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isStrictOffline: Boolean,
    voicePitch: Float,
    speechRate: Float,
    autoSpeak: Boolean,
    currentLanguagePack: String,
    apiKey: String,
    onUpdateOfflineMode: (Boolean) -> Unit,
    onUpdateVoicePitch: (Float) -> Unit,
    onUpdateSpeechRate: (Float) -> Unit,
    onUpdateAutoSpeak: (Boolean) -> Unit,
    onSelectLanguagePack: (String) -> Unit,
    onUpdateApiKey: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var tempApiKey by remember { mutableStateOf(apiKey) }
    var selectedLang by remember { mutableStateOf(currentLanguagePack) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSpaceBackground,
        topBar = {
            TopAppBar(
                title = { Text("JARVIS System Settings", color = ArcCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ArcCyan)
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Network & Offline Mode
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberCardBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🌐 Connectivity & Engine Mode", color = ArcCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Strict Offline Mode", color = DarkTextPrimary, fontWeight = FontWeight.Medium)
                            Text("Force JARVIS to run entirely on offline device engines", color = DarkTextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isStrictOffline,
                            onCheckedChange = { onUpdateOfflineMode(it) },
                            modifier = Modifier.testTag("offline_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = ArcCyan, checkedTrackColor = CyberSurfaceGlow)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Cloud Gemini API Key", color = DarkTextPrimary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = tempApiKey,
                        onValueChange = { tempApiKey = it },
                        placeholder = { Text("Enter Gemini API key for cloud features", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("api_key_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArcCyan,
                            unfocusedBorderColor = CyberCardBorder
                        ),
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    onUpdateApiKey(tempApiKey)
                                    Toast.makeText(context, "API key updated!", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save key", tint = ArcCyan)
                            }
                        }
                    )
                }
            }

            // Section 2: Voice & Language Packs (Option 3A & 3C)
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberCardBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🗣️ Voice Speech & Language Packs", color = ArcCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Auto Read-Aloud Responses", color = DarkTextPrimary)
                        Switch(
                            checked = autoSpeak,
                            onCheckedChange = { onUpdateAutoSpeak(it) },
                            modifier = Modifier.testTag("auto_speak_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Voice Pitch: ${String.format("%.1f", voicePitch)}x", color = DarkTextPrimary, fontSize = 12.sp)
                    Slider(
                        value = voicePitch,
                        onValueChange = { onUpdateVoicePitch(it) },
                        valueRange = 0.5f..2.0f,
                        modifier = Modifier.testTag("pitch_slider"),
                        colors = SliderDefaults.colors(thumbColor = ArcCyan, activeTrackColor = ArcCyan)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Speech Rate: ${String.format("%.1f", speechRate)}x", color = DarkTextPrimary, fontSize = 12.sp)
                    Slider(
                        value = speechRate,
                        onValueChange = { onUpdateSpeechRate(it) },
                        valueRange = 0.5f..2.0f,
                        modifier = Modifier.testTag("rate_slider"),
                        colors = SliderDefaults.colors(thumbColor = ArcCyan, activeTrackColor = ArcCyan)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Select Offline Language Pack:", color = DarkTextPrimary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val packs = listOf(
                        "en_US" to "English (US)",
                        "es_ES" to "Spanish (Español)",
                        "fr_FR" to "French (Français)",
                        "de_DE" to "German (Deutsch)",
                        "ja_JP" to "Japanese (日本語)",
                        "zh_CN" to "Chinese (中文)",
                        "pt_BR" to "Portuguese (Brasil)"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        packs.forEach { (code, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (selectedLang == code) CyberSurfaceGlow else DeepSpaceBackground, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, color = if (selectedLang == code) ArcCyan else DarkTextPrimary, fontSize = 13.sp)
                                RadioButton(
                                    selected = selectedLang == code,
                                    onClick = {
                                        selectedLang = code
                                        onSelectLanguagePack(code)
                                        Toast.makeText(context, "Voice pack switched to $label", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = ArcCyan)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
