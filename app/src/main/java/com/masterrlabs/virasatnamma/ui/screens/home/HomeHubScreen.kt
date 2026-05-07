package com.masterrlabs.virasatnamma.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.masterrlabs.virasatnamma.ui.navigation.VirasatRoutes
import com.masterrlabs.virasatnamma.ui.theme.*

@Composable
fun HomeHubScreen(
    navController: NavController,
    userName: String,
    userEmail: String,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(userEmail) { viewModel.initialize(userName, userEmail) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = NavyDeep,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(VirasatRoutes.HERITAGE_AGENT) },
                containerColor = Terracotta,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "AI Historian",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {
                // Header
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Namaskara 🙏", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text(userName, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(NavyCard)
                            .clickable { 
                                navController.navigate(VirasatRoutes.profileRoute(userName, userEmail, uiState.stamps.size)) 
                            }, 
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "Profile", tint = AccentGold, modifier = Modifier.size(32.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                AiInsightCard(insight = uiState.aiInsight, isLoading = uiState.isAiLoading)

                Spacer(modifier = Modifier.height(32.dp))
                
                // ── Digital Passport Section ────────────────────────────────
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Digital Passport", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { navController.navigate(VirasatRoutes.passportRoute(userName, userEmail)) }) {
                        Text("View All", color = AccentGold, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AccentGold)
                    }
                } else if (uiState.stamps.isEmpty()) {
                    // FLAGSHIP UX: Adventure Card (Empty State)
                    AdventureCard { navController.navigate(VirasatRoutes.WAYFINDER) }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(uiState.stamps) { stamp ->
                            StampCard(stamp.siteName)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text("Explore", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                NavCard(title = "Wayfinder Radar", sub = "Geospatial Discovery", icon = Icons.Filled.Explore, color = TealBright) { navController.navigate(VirasatRoutes.WAYFINDER) }
                NavCard(title = "Cipher Scanner", sub = "Unlock Secret Legends", icon = Icons.Filled.QrCodeScanner, color = AccentGold) { navController.navigate(VirasatRoutes.CIPHER_SCANNER) }
                NavCard(title = "Bilingual Guide", sub = "Heritage Narratives", icon = Icons.Filled.HistoryEdu, color = AccentGoldLight) { navController.navigate(VirasatRoutes.VOICE_GUIDE) }
            }
        }
    }
}

@Composable
fun AdventureCard(onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Terracotta.copy(alpha = 0.15f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Terracotta.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Your Heritage Collection is empty! 🏺", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Explore the Wayfinder Radar to unlock your first legend and add it to your digital passport.",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Expedition", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StampCard(name: String) {
    Card(
        modifier = Modifier.size(140.dp, 100.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = TealBright, modifier = Modifier.size(20.dp))
            Text(name, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 2)
        }
    }
}

@Composable
fun NavCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = NavyCard)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun AiInsightCard(insight: String?, isLoading: Boolean) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = NavyCard)) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AccentGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI HERITAGE INSIGHT", style = MaterialTheme.typography.labelSmall, color = AccentGold, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (isLoading) LinearProgressIndicator(color = AccentGold, modifier = Modifier.fillMaxWidth().height(2.dp))
            else Text(insight ?: "The archives are opening...", color = TextPrimary, fontSize = 14.sp)
        }
    }
}
