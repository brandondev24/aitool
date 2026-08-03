package com.example.data.model

import java.util.UUID

enum class MessageAuthor {
    USER, JARVIS, SYSTEM
}

enum class MessageType {
    TEXT, CODE, IMAGE, DEVICE_ACTION, APP_PREVIEW
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val author: MessageAuthor,
    val text: String,
    val messageType: MessageType = MessageType.TEXT,
    val codeSnippet: String? = null,
    val codeLanguage: String? = null,
    val imageUrl: String? = null,
    val imagePrompt: String? = null,
    val imageFilter: String? = null,
    val actionName: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isSpoken: Boolean = false,
    val testTag: String = "chat_message_item"
)
