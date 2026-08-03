package com.example.engine

class WakeWordManager(
    private val onWakeWordDetected: (String) -> Unit
) {
    var isListeningForWakeWord: Boolean = true
    var wakeWordSensitivity: Float = 0.8f

    fun processAudioInput(transcript: String): Boolean {
        if (!isListeningForWakeWord) return false
        val lower = transcript.lowercase()
        if (lower.contains("jarvis") || lower.contains("hey jarvis") || lower.contains("ok jarvis")) {
            val command = lower.replace("hey jarvis", "")
                .replace("ok jarvis", "")
                .replace("jarvis", "")
                .trim()
            onWakeWordDetected(command.ifEmpty { "Hello JARVIS" })
            return true
        }
        return false
    }
}
