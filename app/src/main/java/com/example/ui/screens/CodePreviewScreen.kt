package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.engine.ProjectExporter
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CodePreviewScreen(
    codeSnippet: String,
    language: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeepSpaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("JARVIS Live Sandbox Runner", color = ArcCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Live execution environment ($language)", color = DarkTextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("preview_back_btn")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ArcCyan)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("JARVIS Code", codeSnippet)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = ArcCyan)
                    }
                    IconButton(
                        onClick = {
                            val msg = ProjectExporter.exportCodeBundle(context, codeSnippet, language, "jarvis_app")
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.testTag("export_zip_btn")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "Export bundle", tint = NeonGold)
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
            // Live Interactive Sandbox Render Area
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepSpaceBackground)
            ) {
                if (language.lowercase() == "html" || language.lowercase() == "web" || language.lowercase() == "javascript") {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                webViewClient = WebViewClient()
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                loadDataWithBaseURL(null, codeSnippet, "text/html", "UTF-8", null)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Compose / Kotlin Code Preview Display
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CyberCardBackground),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("🧩 Android Kotlin Component Preview", color = ArcCyan, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "This component is generated as clean Kotlin Jetpack Compose code. Tap 'Export' above to download into your Android Studio workspace.",
                                    color = DarkTextPrimary,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("JARVIS Compose", codeSnippet))
                                        Toast.makeText(context, "Kotlin Compose code copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ArcCyan, contentColor = Color.Black)
                                ) {
                                    Text("Copy Jetpack Compose File")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
