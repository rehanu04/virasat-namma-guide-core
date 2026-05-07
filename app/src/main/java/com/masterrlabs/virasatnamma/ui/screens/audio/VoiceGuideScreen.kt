package com.masterrlabs.virasatnamma.ui.screens.audio

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masterrlabs.virasatnamma.ui.theme.*
import java.util.Locale

@Composable
fun VoiceGuideScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }
    var currentText by remember { mutableStateOf("Select a site to hear its story...") }
    var selectedLanguage by remember { mutableStateOf("en") } // "en" or "kn"
    
    // Mock sites for demonstration - in production, these would come from repository
    val sites = listOf(
        SiteNarrative("site_001", "Bangalore Palace", "Built in 1887 by Chamaraja Wodeyar, this palace is inspired by Windsor Castle. It features Tudor-style architecture with fortified towers and battlements.", "ಬೆಂಗಳೂರು ಅರಮನೆಯನ್ನು ೧೮೮೭ ರಲ್ಲಿ ಚಾಮರಾಜ ಒಡೆಯರ್ ನಿರ್ಮಿಸಿದರು. ಇದು ವಿಂಡ್ಸರ್ ಕೋಟೆಯಿಂದ ಸ್ಫೂರ್ತಿ ಪಡೆದ ಟ್ಯೂಡರ್ ಶೈಲಿಯ ವಾಸ್ತುಶಿಲ್ಪವನ್ನು ಹೊಂದಿದೆ."),
        SiteNarrative("site_002", "Vidhana Soudha", "The seat of the state legislature of Karnataka, built in 1956. It is a magnificent example of Neo-Dravidian architecture.", "ವಿಧಾನಸೌಧವು ಕರ್ನಾಟಕ ರಾಜ್ಯ ಶಾಸಕಾಂಗದ ಕೇಂದ್ರವಾಗಿದೆ, ಇದನ್ನು ೧೯೫೬ ರಲ್ಲಿ ನಿರ್ಮಿಸಲಾಯಿತು. ಇದು ನವ-ದ್ರಾವಿಡ ವಾಸ್ತುಶಿಲ್ಪದ ಭವ್ಯ ಉದಾಹರಣೆಯಾಗಿದೆ."),
        SiteNarrative("site_003", "Tipu Summer Palace", "Completed in 1791, this palace was Tipu Sultan's summer residence. It is made entirely of teak wood.", "೧೭೯೧ ರಲ್ಲಿ ಪೂರ್ಣಗೊಂಡ ಈ ಅರಮನೆಯು ಟಿಪ್ಪು ಸುಲ್ತಾನರ ಬೇಸಿಗೆಯ ನಿವಾಸವಾಗಿತ್ತು. ಇದನ್ನು ಸಂಪೂರ್ಣವಾಗಿ ತೇಗದ ಮರದಿಂದ ನಿರ್ಮಿಸಲಾಗಿದೆ.")
    )
    
    var selectedSite by remember { mutableStateOf(sites[0]) }

    DisposableEffect(Unit) {
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true
            }
        }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    fun speak() {
        val text = if (selectedLanguage == "en") selectedSite.historyEn else selectedSite.historyKn
        val locale = if (selectedLanguage == "en") Locale.US else Locale("kn", "IN")
        
        tts?.apply {
            language = locale
            speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun stop() {
        tts?.stop()
    }

    Box(modifier = Modifier.fillMaxSize().background(NavyDeep)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextPrimary)
                }
                Text("AI Audio Guide", style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // AI Narrator Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = NavyCard,
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        selectedSite.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AccentGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        if (selectedLanguage == "en") selectedSite.historyEn else selectedSite.historyKn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(
                            onClick = { speak() },
                            enabled = isTtsReady,
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = NavyDeep),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Narrate")
                        }
                        
                        OutlinedButton(
                            onClick = { stop() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.White)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Stop")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Language Selector
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(NavyCard)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                LanguageButton("English", selectedLanguage == "en") { selectedLanguage = "en" }
                LanguageButton("ಕನ್ನಡ", selectedLanguage == "kn") { selectedLanguage = "kn" }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Site Selector
            Text("Select Heritage Site", style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(16.dp))
            
            sites.forEach { site ->
                SiteItem(site = site, isSelected = selectedSite.id == site.id) {
                    selectedSite = site
                    stop()
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = TealBright)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Narrations are AI-generated based on historical records. Internet required for live updates.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) AccentGold else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (isSelected) NavyDeep else TextSecondary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SiteItem(site: SiteNarrative, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = if (isSelected) NavyCard else Color.Transparent),
        border = if (isSelected) null else ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(NavyBorder))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (isSelected) AccentGold else TextSecondary))
            Spacer(modifier = Modifier.width(16.dp))
            Text(site.name, color = if (isSelected) Color.White else TextSecondary, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

data class SiteNarrative(val id: String, val name: String, val historyEn: String, val historyKn: String)
