package com.example.engine

import android.content.Context
import com.example.data.model.ChatMessage
import com.example.data.model.MessageAuthor
import com.example.data.model.MessageType
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiEngine(private val context: Context) {

    private val offlineExecutor = OfflineTaskExecutor(context)
    var isStrictOffline: Boolean = false
    var userApiKey: String = ""

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun processUserPrompt(prompt: String, styleFilter: String = "Cyberpunk Neon"): ChatMessage = withContext(Dispatchers.IO) {
        val lower = prompt.lowercase().trim()

        // 1. Device Toggles & System Intents
        if (lower.contains("wifi") || lower.contains("wi-fi")) {
            val res = offlineExecutor.openSettings("wifi")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "WiFi Settings")
        }
        if (lower.contains("bluetooth")) {
            val res = offlineExecutor.openSettings("bluetooth")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Bluetooth Settings")
        }
        if (lower.contains("battery settings") || lower.contains("battery saver")) {
            val res = offlineExecutor.openSettings("battery")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Battery Saver")
        }
        if (lower.contains("battery") || lower.contains("power level") || lower.contains("diagnostics")) {
            val diag = offlineExecutor.getDiagnosticInfo()
            val text = "⚡ **System Diagnostics**:\n• Battery: ${diag.batteryPercentage}% ${if (diag.isCharging) "(Charging 🔌)" else "(Discharging)"}\n• Free Storage: ${diag.freeStorageMB} MB / ${diag.totalStorageMB} MB\n• Architecture: ${diag.cpuArchitecture}\n• OS: ${diag.osVersion}"
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = text, messageType = MessageType.DEVICE_ACTION, actionName = "System Specs")
        }
        if (lower.contains("camera")) {
            val res = offlineExecutor.openApp("camera")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Camera")
        }
        if (lower.contains("maps") || lower.contains("location")) {
            val res = offlineExecutor.openApp("maps")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Maps")
        }
        if (lower.contains("contacts")) {
            val res = offlineExecutor.openApp("contacts")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Contacts")
        }
        if (lower.contains("timer") || lower.contains("set timer")) {
            val mins = Regex("\\d+").find(lower)?.value?.toIntOrNull() ?: 5
            val res = offlineExecutor.setTimer(mins, "JARVIS Task")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Timer ($mins mins)")
        }
        if (lower.contains("alarm")) {
            val res = offlineExecutor.setAlarm(8, 0, "Morning Alarm")
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.DEVICE_ACTION, actionName = "Alarm (08:00 AM)")
        }
        if (lower.startsWith("calc") || lower.startsWith("math") || lower.matches(Regex(".*\\d+\\s*[*+x/÷-]\\s*\\d+.*"))) {
            val expr = lower.replace("calc", "").replace("math", "").replace("calculate", "").trim()
            val res = offlineExecutor.calculateMath(if (expr.isEmpty()) "12 * 8 + 45" else expr)
            return@withContext ChatMessage(author = MessageAuthor.JARVIS, text = res, messageType = MessageType.TEXT)
        }

        // 2. Image Generation Request
        if (lower.contains("image") || lower.contains("draw") || lower.contains("generate picture") || lower.contains("photo")) {
            val imagePromptText = prompt.replace(Regex("(?i)(generate|draw|create|an|a|image|picture|photo|of)"), "").trim().ifEmpty { "Cyberpunk neon city skyline at night with flying cars" }
            val styledPrompt = "$imagePromptText, style: $styleFilter, 8k resolution, glowing neon lighting"
            // Use arc reactor sample image asset or high quality sample vector representation
            return@withContext ChatMessage(
                author = MessageAuthor.JARVIS,
                text = "🎨 **Generated AI Image Asset**:\n\"$styledPrompt\"",
                messageType = MessageType.IMAGE,
                imageUrl = "file:///android_asset/sample_image.png",
                imagePrompt = styledPrompt,
                imageFilter = styleFilter
            )
        }

        // 3. Web App / Code Building Request
        if (lower.contains("build app") || lower.contains("create app") || lower.contains("calculator app") || lower.contains("game") || lower.contains("html") || lower.contains("web app")) {
            val (code, lang) = when {
                lower.contains("game") || lower.contains("pong") -> Pair(
                    """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Arcade Reflex Game</title>
<style>
  body { background: #090D16; color: #00F0FF; font-family: monospace; display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100vh; margin: 0; }
  h2 { margin-bottom: 5px; text-shadow: 0 0 10px #00F0FF; }
  #box { width: 120px; height: 120px; background: #131B2E; border: 3px solid #00F0FF; border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 24px; cursor: pointer; transition: 0.1s; }
  #score { font-size: 20px; margin-top: 15px; color: #FFC300; }
  button { margin-top: 15px; background: #00F0FF; color: #000; border: none; padding: 10px 20px; font-weight: bold; border-radius: 8px; cursor: pointer; }
</style>
</head>
<body>
  <h2>⚡ ARCADE REFLEX</h2>
  <div id="box" onclick="hit()">TAP!</div>
  <div id="score">Score: 0</div>
  <button onclick="reset()">Reset Game</button>
  <script>
    let score = 0;
    function hit() {
      score += 10;
      document.getElementById('score').innerText = 'Score: ' + score;
      const b = document.getElementById('box');
      b.style.transform = 'scale(0.9)';
      setTimeout(() => b.style.transform = 'scale(1)', 100);
    }
    function reset() { score = 0; document.getElementById('score').innerText = 'Score: 0'; }
  </script>
</body>
</html>""", "html"
                )
                lower.contains("kotlin") || lower.contains("compose") -> Pair(
                    """package com.jarvis.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun JarvisCounterCard() {
    var count by remember { mutableStateOf(0) }
    Card(
        modifier = Modifier.padding(16.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("JARVIS Quantum Counter", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Count: ${'$'}count", style = MaterialTheme.typography.displaySmall)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { count++ }) { Text("Increment") }
                OutlinedButton(onClick = { count = 0 }) { Text("Reset") }
            }
        }
    }
}""", "kotlin"
                )
                else -> Pair(
                    """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>JARVIS Cyber Calculator</title>
<style>
  body { background: #090D16; color: #00F0FF; font-family: sans-serif; display: flex; align-items: center; justify-content: center; height: 100vh; margin: 0; }
  .calc { background: #131B2E; border: 2px solid #00F0FF; padding: 20px; border-radius: 16px; width: 260px; box-shadow: 0 0 20px rgba(0,240,255,0.2); }
  #display { width: 100%; height: 45px; background: #090D16; border: 1px solid #1F2E4A; color: #00F0FF; font-size: 22px; text-align: right; padding: 5px; box-sizing: border-box; margin-bottom: 15px; border-radius: 8px; }
  .grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; }
  button { height: 45px; background: #1C2942; color: #fff; border: 1px solid #00F0FF; border-radius: 8px; font-size: 18px; font-weight: bold; cursor: pointer; }
  button.op { background: #00F0FF; color: #000; }
</style>
</head>
<body>
  <div class="calc">
    <input type="text" id="display" readonly value="0">
    <div class="grid">
      <button onclick="clr()">C</button>
      <button onclick="press('/')" class="op">÷</button>
      <button onclick="press('*')" class="op">×</button>
      <button onclick="press('-')" class="op">-</button>
      <button onclick="press('7')">7</button>
      <button onclick="press('8')">8</button>
      <button onclick="press('9')">9</button>
      <button onclick="press('+')" class="op">+</button>
      <button onclick="press('4')">4</button>
      <button onclick="press('5')">5</button>
      <button onclick="press('6')">6</button>
      <button onclick="calc()" class="op">=</button>
      <button onclick="press('1')">1</button>
      <button onclick="press('2')">2</button>
      <button onclick="press('3')">3</button>
      <button onclick="press('0')">0</button>
    </div>
  </div>
  <script>
    let d = document.getElementById('display');
    function press(v) { if(d.value === '0') d.value = ''; d.value += v; }
    function clr() { d.value = '0'; }
    function calc() { try { d.value = eval(d.value); } catch(e) { d.value = 'Error'; } }
  </script>
</body>
</html>""", "html"
                )
            }

            return@withContext ChatMessage(
                author = MessageAuthor.JARVIS,
                text = "⚡ **Generated Micro-App Code** ($lang):\nTap **\"🚀 Run Live App Preview\"** below to test it interactively in the embedded sandbox view!",
                messageType = MessageType.APP_PREVIEW,
                codeSnippet = code,
                codeLanguage = lang
            )
        }

        // 4. Try Cloud Gemini API if key is present & offline mode disabled
        val apiKey = userApiKey.ifEmpty { BuildConfig.GEMINI_API_KEY }
        if (!isStrictOffline && apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val responseText = callGeminiRestApi(apiKey, prompt)
                if (responseText.isNotEmpty()) {
                    return@withContext ChatMessage(
                        author = MessageAuthor.JARVIS,
                        text = responseText,
                        messageType = if (responseText.contains("```")) MessageType.CODE else MessageType.TEXT
                    )
                }
            } catch (e: Exception) {
                // fallback to offline response
            }
        }

        // 5. Intelligent Offline Responses
        val offlineAnswer = when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Greetings! I am JARVIS, your intelligent personal AI assistant. I am fully operational and ready to run code, build apps, control device settings, generate images, or perform calculations offline."
            lower.contains("who are you") || lower.contains("what can you do") ->
                "I am **JARVIS** — your hybrid offline/online AI companion built with Jetpack Compose. Capabilities:\n• **Phone Automation**: Control Wi-Fi, Bluetooth, Battery Saver, Launch Apps & Alarms.\n• **App Builder**: Generate interactive HTML5 & Compose micro-apps with live in-app sandbox previews.\n• **Image Generation**: Multi-prompt image previewer with style filters.\n• **Voice & Speech**: Offline Multilingual TTS with pitch & rate customization."
            lower.contains("code") ->
                "Here is a code snippet for you:\n```kotlin\nfun jarvisStatus(): String {\n    return \"JARVIS Arc Reactor Online - All Systems 100%\"\n}\n```\nTap '🚀 Run Live App Preview' on HTML code blocks to test them in real-time."
            else ->
                "I have processed your query offline. As JARVIS, I am ready to assist you. Try asking me to: 'Set a timer for 5 minutes', 'Generate a calculator app', 'Check battery diagnostics', or 'Draw a cyberpunk city'."
        }

        return@withContext ChatMessage(
            author = MessageAuthor.JARVIS,
            text = offlineAnswer,
            messageType = MessageType.TEXT
        )
    }

    private fun callGeminiRestApi(apiKey: String, prompt: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
        val json = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", "You are JARVIS, an advanced AI assistant. Keep responses helpful and concise. User: $prompt") })
                    })
                })
            })
        }

        val requestBody = json.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(url).post(requestBody).build()
        val response = httpClient.newCall(request).execute()

        val respStr = response.body?.string() ?: ""
        if (response.isSuccessful && respStr.isNotEmpty()) {
            val root = JSONObject(respStr)
            val candidates = root.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCand = candidates.getJSONObject(0)
                val content = firstCand.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    return parts.getJSONObject(0).optString("text", "")
                }
            }
        }
        return ""
    }
}
