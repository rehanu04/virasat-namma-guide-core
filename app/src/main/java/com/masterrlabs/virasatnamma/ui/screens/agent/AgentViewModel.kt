package com.masterrlabs.virasatnamma.ui.screens.agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterrlabs.virasatnamma.data.model.ChatRequest
import com.masterrlabs.virasatnamma.data.model.ChatResponse
import com.masterrlabs.virasatnamma.data.remote.VirasatApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class Message(
    val content: String,
    val isUser: Boolean,
    val navigationSiteId: String? = null
)

data class ChatUiState(
    val messages: List<Message> = listOf(Message("Greetings, explorer! I am the Virasat Historian. Which part of Bangalore's rich history shall we uncover today?", false)),
    val isTyping: Boolean = false,
    val hasError: Boolean = false,
    val lastText: String? = null
)

@HiltViewModel
class AgentViewModel @Inject constructor(
    private val api: VirasatApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = Message(text, true)
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMsg,
            isTyping = true,
            hasError = false,
            lastText = text
        )

        performChat(text)
    }

    fun retryLast() {
        val last = _uiState.value.lastText ?: return
        _uiState.value = _uiState.value.copy(isTyping = true, hasError = false)
        performChat(last)
    }

    private fun performChat(text: String) {
        viewModelScope.launch {
            try {
                // Production-grade 30s timeout
                withTimeout(30000) {
                    val response = api.getAiChat(ChatRequest(text))
                    if (response.isSuccessful) {
                        val rawText = response.body()?.response ?: "The records are dusty, I cannot find that answer."
                        
                        val navTag = Regex("\\[NAVIGATE:(.*?)\\]").find(rawText)
                        val siteId = navTag?.groupValues?.get(1)
                        val cleanText = rawText.replace(Regex("\\[NAVIGATE:.*?\\]"), "").trim()
                        
                        _uiState.value = _uiState.value.copy(
                            messages = _uiState.value.messages + Message(cleanText, false, siteId),
                            isTyping = false,
                            hasError = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(isTyping = false, hasError = true)
                    }
                }
            } catch (e: Exception) {
                // Log for bug squashing
                println("Agent Error: ${e.message}")
                _uiState.value = _uiState.value.copy(isTyping = false, hasError = true)
            }
        }
    }
}
