package com.masterrlabs.virasatnamma.ui.screens.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.masterrlabs.virasatnamma.ui.theme.*
import kotlinx.coroutines.delay

private val NARRATIVE_TRACKS = listOf(
    NarrativeTrack(
        title = "Bangalore Palace — Royal History",
        description = "This spoken guide details the history of Bangalore Palace, from its Windsor-inspired architecture to the royal lifestyle of the Wodeyars. Listen to descriptions of the magnificent Durbar Hall and the unique wood carvings.",
        url = "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    ),
    NarrativeTrack(
        title = "Vidhana Soudha — Democratic Pride",
        description = "A detailed audio narrative of India's largest legislative building. Learn about Kengal Hanumanthaiah's vision, the Neo-Dravidian architecture, and the symbolic significance of the 'Government's Work is God's Work' inscription.",
        url = "https://www.learningcontainer.com/wp-content/uploads/2020/02/Kalimba.mp3"
    ),
    NarrativeTrack(
        title = "Tipu Sultan's Palace — Teak Masterpiece",
        description = "Discover the intricate details of the Summer Palace of Tipu Sultan. This guide focuses on the Indo-Islamic architecture, the teak wood construction without nails, and the historical frescos depicting royal battles.",
        url = "https://file-examples.com/wp-content/storage/2017/11/file_example_MP3_700KB.mp3"
    )
)

data class NarrativeTrack(val title: String, val description: String, val url: String)

@Composable
fun EchoChamberScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var currentTrackIndex by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }

    val currentTrack = NARRATIVE_TRACKS[currentTrackIndex]

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(NARRATIVE_TRACKS[0].url))
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            if (exoPlayer.isPlaying) {
                currentPositionMs = exoPlayer.currentPosition
                durationMs = exoPlayer.duration.coerceAtLeast(1L)
                sliderPosition = currentPositionMs.toFloat() / durationMs.toFloat()
            }
            delay(500)
        }
    }

    fun loadTrack(index: Int) {
        currentTrackIndex = index
        exoPlayer.setMediaItem(MediaItem.fromUri(NARRATIVE_TRACKS[index].url))
        exoPlayer.prepare()
        exoPlayer.play()
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyDeep)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextPrimary)
                }
                Text("Voice Guide", style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Narrative Header ──────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(24.dp)).background(NavyCard),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = AccentGold, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(currentTrack.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, textAlign = TextAlign.Center)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Controls ─────────────────────────────────────────────────
            Slider(
                value = sliderPosition,
                onValueChange = { sliderPosition = it },
                onValueChangeFinished = { exoPlayer.seekTo((sliderPosition * durationMs).toLong()) },
                colors = SliderDefaults.colors(thumbColor = AccentGold, activeTrackColor = AccentGold)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { loadTrack((currentTrackIndex - 1 + NARRATIVE_TRACKS.size) % NARRATIVE_TRACKS.size) }) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(36.dp))
                }
                FloatingActionButton(
                    onClick = { if (isPlaying) exoPlayer.pause() else exoPlayer.play() },
                    containerColor = AccentGold,
                    contentColor = NavyDeep,
                    shape = CircleShape
                ) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                }
                IconButton(onClick = { loadTrack((currentTrackIndex + 1) % NARRATIVE_TRACKS.size) }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(36.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ── Scrolling Description Block ──────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavyCard),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = AccentGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SITE DESCRIPTION", style = MaterialTheme.typography.labelSmall, color = AccentGold, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = currentTrack.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
