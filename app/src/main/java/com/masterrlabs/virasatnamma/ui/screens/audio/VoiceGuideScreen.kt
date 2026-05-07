package com.masterrlabs.virasatnamma.ui.screens.audio

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masterrlabs.virasatnamma.data.model.HeritageSite
import com.masterrlabs.virasatnamma.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceGuideScreen(
    selectedSiteId: String = "none",
    onBack: () -> Unit,
    viewModel: VoiceGuideViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    LaunchedEffect(selectedSiteId, uiState.sites) {
        if (selectedSiteId != "none" && uiState.sites.isNotEmpty()) {
            val index = uiState.sites.indexOfFirst { it.id == selectedSiteId }
            if (index != -1) {
                viewModel.selectSite(uiState.sites[index])
                listState.animateScrollToItem(index)
            }
        }
    }

    Scaffold(
        containerColor = NavyDeep,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Heritage Narratives", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentGold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = NavyDeep)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentGold)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(uiState.sites) { _, site ->
                        val isSelected = uiState.activeSite?.id == site.id
                        AudioGuideItem(
                            site = site,
                            isSelected = isSelected,
                            isSpeaking = isSelected && uiState.isPlaying,
                            onPlay = { 
                                viewModel.selectSite(site)
                                viewModel.startPlayback()
                                tts?.speak(site.historyEn ?: "No history available", TextToSpeech.QUEUE_FLUSH, null, null)
                            },
                            onStop = { 
                                viewModel.stopPlayback()
                                tts?.stop()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AudioGuideItem(
    site: HeritageSite,
    isSelected: Boolean,
    isSpeaking: Boolean,
    onPlay: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) NavyCard else NavyDeep.copy(alpha = 0.5f)
        ),
        border = if (isSelected) BorderStroke(1.dp, AccentGold) else BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(if (isSpeaking) Terracotta else NavyDeep, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSpeaking) {
                    WaveformAnimation()
                } else {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, tint = AccentGold)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(site.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(if (isSpeaking) "Narrating..." else "Bilingual Audio Guide", color = TextSecondary, fontSize = 12.sp)
            }
            
            IconButton(
                onClick = if (isSpeaking) onStop else onPlay,
                modifier = Modifier.background(if (isSpeaking) Color.Red.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f), CircleShape)
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isSpeaking) Color.Red else AccentGold
                )
            }
        }
    }
}

@Composable
fun WaveformAnimation() {
    val infiniteTransition = rememberInfiniteTransition()
    val heightScale by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(400), RepeatMode.Reverse)
    )
    
    Row(
        modifier = Modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) {
            Box(modifier = Modifier.width(3.dp).fillMaxHeight(heightScale).background(Color.White, RoundedCornerShape(2.dp)))
        }
    }
}
