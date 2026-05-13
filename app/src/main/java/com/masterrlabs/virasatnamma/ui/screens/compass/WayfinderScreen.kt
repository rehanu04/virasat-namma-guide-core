package com.masterrlabs.virasatnamma.ui.screens.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.location.*
import com.masterrlabs.virasatnamma.data.model.HeritageSite
import com.masterrlabs.virasatnamma.ui.theme.*
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WayfinderScreen(
    onBack: () -> Unit,
    onViewDetails: (String) -> Unit
) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    
    var currentLat by remember { mutableStateOf(12.9716) }
    var currentLon by remember { mutableStateOf(77.5946) }
    var heading by remember { mutableStateOf(0f) }
    var selectedSite by remember { mutableStateOf<HeritageSite?>(null) }
    var isRadarView by remember { mutableStateOf(true) }
    
    // Modern Sensor State
    val accelerometerReading = remember { FloatArray(3) }
    val magnetometerReading = remember { FloatArray(3) }
    val rotationMatrix = remember { FloatArray(9) }
    val orientationAngles = remember { FloatArray(3) }

    val sites = remember {
        listOf(
            HeritageSite("site_001", "Bangalore Palace", "Royal residence", 12.9988, 77.5921, "", "", "", "", null, null, null),
            HeritageSite("site_002", "Vidhana Soudha", "Legislative house", 12.9796, 77.5912, "", "", "", "", null, null, null),
            HeritageSite("site_003", "Tipu Sultan Palace", "Summer residence", 12.9593, 77.5738, "", "", "", "", null, null, null),
            HeritageSite("site_004", "Hampi", "Ancient ruins", 15.3350, 76.4600, "", "", "", "", null, null, null),
            HeritageSite("site_005", "Belur Chennakesava", "Hoysala masterpiece", 13.1625, 75.8596, "", "", "", "", null, null, null),
            HeritageSite("site_006", "Mysore Palace", "Amba Vilas", 12.3052, 76.6552, "", "", "", "", null, null, null),
            HeritageSite("site_007", "Halebidu", "Hoysaleswara Temple", 13.2119, 75.9926, "", "", "", "", null, null, null),
            HeritageSite("site_008", "Pattadakal", "Chalukya temples", 15.9485, 75.8166, "", "", "", "", null, null, null),
            HeritageSite("site_009", "Gol Gumbaz", "Bijapur dome", 16.8301, 75.7360, "", "", "", "", null, null, null),
            HeritageSite("site_010", "Shravanabelagola", "Bahubali statue", 12.8550, 76.4850, "", "", "", "", null, null, null)
        )
    }

    DisposableEffect(Unit) {
        // Sensor logic disabled for static North-up radar stability
        heading = 0f
        onDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wayfinder Explorer", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentGold)
                    }
                },
                actions = {
                    IconButton(onClick = { isRadarView = !isRadarView }) {
                        Icon(
                            if (isRadarView) Icons.Default.List else Icons.Default.Radar,
                            contentDescription = "Toggle View",
                            tint = AccentGold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDeep)
            )
        },
        containerColor = NavyDeep
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isRadarView) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Static North-Up Radar (50km Discovery)", color = TextSecondary, fontSize = 13.sp)
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    WayfinderRadar(
                        heading = 0f, // Forced North-up
                        userLat = currentLat,
                        userLon = currentLon,
                        sites = sites,
                        onSiteClick = { selectedSite = it }
                    )
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    
                    selectedSite?.let { site ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NavyCard),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(2.dp, Terracotta)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentGold)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(site.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { onViewDetails(site.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Deep Dive into History", color = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(sites) { site ->
                        Card(
                            onClick = { onViewDetails(site.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NavyCard),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentGold)
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(site.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(site.description, color = TextSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WayfinderRadar(
    heading: Float,
    userLat: Double,
    userLon: Double,
    sites: List<HeritageSite>,
    onSiteClick: (HeritageSite) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse)
    )

    val maxDistance = 50.0 // 50km Discovery Radius
    val minRadiusFactor = 0.2f // Minimum 20% radius offset to prevent center clumping

    Box(modifier = Modifier.size(320.dp)) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(NavyCard, NavyDeep)))
            .pointerInput(sites, userLat, userLon, heading) {
                detectTapGestures { tapOffset ->
                    val center = Offset(size.width.toFloat() / 2f, size.height.toFloat() / 2f)
                    val radarRadius = size.width.toFloat() / 2f
                    val minRadiusPx = radarRadius * minRadiusFactor
                    
                    sites.forEach { site ->
                        val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude).toFloat()
                        val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                        
                        // Normalized distance with min offset
                        val normalizedDist = (dist / maxDistance).coerceAtMost(1.0)
                        val scaledDist = minRadiusPx + (normalizedDist * (radarRadius - minRadiusPx - 20.dp.toPx()))
                        
                        val angle = (bearing - heading + 360) % 360
                        val blipX = (center.x + scaledDist * sin(Math.toRadians(angle.toDouble()))).toFloat()
                        val blipY = (center.y - scaledDist * cos(Math.toRadians(angle.toDouble()))).toFloat()
                        
                        val hitboxPx = 48.dp.toPx() // Hitbox: 48dp
                        if (sqrt((tapOffset.x - blipX).pow(2) + (tapOffset.y - blipY).pow(2)) < hitboxPx / 2) {
                            onSiteClick(site)
                        }
                    }
                }
            }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radarRadius = size.width / 2f
            val minRadiusPx = radarRadius * minRadiusFactor

            for (i in 1..3) {
                drawCircle(
                    color = Terracotta.copy(alpha = 0.2f),
                    radius = minRadiusPx + (radarRadius - minRadiusPx) * (i / 3f),
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            sites.forEach { site ->
                val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude).toFloat()
                val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                
                val normalizedDist = (dist / maxDistance).coerceAtMost(1.0)
                val scaledDist = minRadiusPx + (normalizedDist * (radarRadius - minRadiusPx - 20.dp.toPx()))
                
                val angle = (bearing - heading + 360) % 360
                val blipX = (center.x + scaledDist * sin(Math.toRadians(angle.toDouble()))).toFloat()
                val blipY = (center.y - scaledDist * cos(Math.toRadians(angle.toDouble()))).toFloat()

                drawCircle(color = AccentGold.copy(alpha = pulseAlpha), radius = 8.dp.toPx(), center = Offset(blipX, blipY))
                drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(blipX, blipY))
            }

            // North Arrow (Fixed)
            val arrowPath = Path().apply {
                moveTo(center.x, center.y - radarRadius + 10.dp.toPx())
                lineTo(center.x - 8.dp.toPx(), center.y - radarRadius + 25.dp.toPx())
                lineTo(center.x + 8.dp.toPx(), center.y - radarRadius + 25.dp.toPx())
                close()
            }
            drawPath(path = arrowPath, color = AccentGold)
            
            drawCircle(color = Color.White.copy(alpha = 0.8f), radius = 4.dp.toPx(), center = center)
        }
    }
}

private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

private fun calculateBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val deltaLambda = Math.toRadians(lon2 - lon1)
    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
    return (Math.toDegrees(atan2(y, x)) + 360) % 360
}
