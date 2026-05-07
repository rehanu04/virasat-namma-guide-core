package com.masterrlabs.virasatnamma.ui.screens.agent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masterrlabs.virasatnamma.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeritageAgentScreen(
    onBack: () -> Unit,
    onStartExpedition: (lat: Double, lon: Double) -> Unit,
    viewModel: AgentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Flagship Fix: Modifier.imePadding() on the outermost Scaffold to prevent keyboard overlap
    Scaffold(
        modifier = Modifier.fillMaxSize().imePadding(),
        containerColor = Color(0xFFF7F9F5),
        topBar = {
            TopAppBar(
                title = { Text("Virasat Historian", fontWeight = FontWeight.Bold, color = Color(0xFF63462D)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF63462D))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Chat Content
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(uiState.messages) { msg ->
                    AgentBubble(msg, onStartExpedition)
                }
                
                if (uiState.isTyping) {
                    item {
                        Text("The Historian is consulting the scrolls...", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.padding(8.dp))
                    }
                }

                if (uiState.hasError) {
                    item {
                        // Flagship UX: Recovery State
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("The Historian is pondering deeply (Connection error).", color = Color(0xFF63462D), fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.retryLast() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63462D)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Retry Connection")
                            }
                        }
                    }
                }
            }

            // Input Area
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ask about Namma Bengaluru...") },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF836C54))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = { 
                            if (inputText.isNotBlank()) {
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier.background(Color(0xFF63462D), CircleShape)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AgentBubble(message: Message, onStart: (Double, Double) -> Unit) {
    val isHampi = message.content.contains("[NAVIGATE:HAMPI]", ignoreCase = true)
    val cleanText = message.content.replace("[NAVIGATE:HAMPI]", "").trim()

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isUser) Color(0xFF836C54).copy(alpha = 0.15f) else Color.White,
            shape = RoundedCornerShape(
                topStart = 20.dp, 
                topEnd = 20.dp, 
                bottomStart = if (message.isUser) 20.dp else 4.dp, 
                bottomEnd = if (message.isUser) 4.dp else 20.dp
            ),
            shadowElevation = if (message.isUser) 0.dp else 2.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(cleanText, color = Color(0xFF63462D), fontSize = 15.sp, lineHeight = 22.sp)
                
                if (isHampi) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onStart(15.3350, 76.4600) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63462D)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("🧭 Start Expedition to Hampi", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
