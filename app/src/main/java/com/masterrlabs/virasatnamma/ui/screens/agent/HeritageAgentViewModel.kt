package com.masterrlabs.virasatnamma.ui.screens.agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterrlabs.virasatnamma.data.model.ChatRequest
import com.masterrlabs.virasatnamma.data.model.ChatResponse
import com.masterrlabs.virasatnamma.data.remote.VirasatApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

data class Message(
    val content: String,
    val isUser: Boolean,
    val navigationSiteId: String? = null
)

data class ChatUiState(
    val messages: List<Message> = listOf(Message("Greetings, explorer! I am the Virasat Historian. Which part of Karnataka's rich history shall we uncover today?", false)),
    val isTyping: Boolean = false,
    val hasError: Boolean = false,
    val errorMessage: String? = null,
    val lastText: String? = null
)

@HiltViewModel
class HeritageAgentViewModel @Inject constructor(
    private val api: VirasatApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _navigationEvent = Channel<String>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = Message(text, true)
        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMsg,
            isTyping = true,
            hasError = false,
            errorMessage = null,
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
                withTimeout(30000) {
                    val response = api.getAiChat(ChatRequest(text))
                    if (response.isSuccessful) {
                        val body = response.body()
                        val rawText = body?.response ?: "The records are dusty, I cannot find that answer."
                        
                        // Check for navigation target
                        val navTag = Regex("\\[NAVIGATE:(.*?)\\]").find(rawText)
                        val siteId = navTag?.groupValues?.get(1)
                        val cleanText = rawText.replace(Regex("\\[NAVIGATE:.*?\\]"), "").trim()
                        
                        _uiState.value = _uiState.value.copy(
                            messages = _uiState.value.messages + Message(cleanText, false, siteId),
                            isTyping = false,
                            hasError = false
                        )

                        // Trigger Navigation if detected
                        siteId?.let { 
                            _navigationEvent.send(it)
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        _uiState.value = _uiState.value.copy(
                            isTyping = false, 
                            hasError = true,
                            errorMessage = "API Error: ${response.code()} - $errorBody"
                        )
                    }
                }
            } catch (e: Exception) {
                println("Agent Error: ${e.message}")
                _uiState.value = _uiState.value.copy(
                    isTyping = false, 
                    hasError = true,
                    errorMessage = e.message ?: "Connectivity Failure"
                )
            }
        }
    }
}
