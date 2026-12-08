package com.lumify.app.data.chat

interface LlmRepository {
    suspend fun sendMessage(messages: List<Map<String, String>>): Result<String>
}
