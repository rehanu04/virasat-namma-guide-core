package com.masterrlabs.virasatnamma.ui.screens.compass

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    var currentLat by remember { mutableStateOf(12.9716) }
    var currentLon by remember { mutableStateOf(77.5946) }
    var heading by remember { mutableStateOf(0f) }
    var selectedSite by remember { mutableStateOf<HeritageSite?>(null) }
    
    // Expanded Database
    val sites = remember {
        listOf(
            HeritageSite("site_001", "Bangalore Palace", "Royal residence", 12.9988, 77.5921, "", "", "", ""),
            HeritageSite("site_002", "Vidhana Soudha", "Legislative house", 12.9796, 77.5912, "", "", "", ""),
            HeritageSite("site_003", "Tipu Sultan Palace", "Summer residence", 12.9593, 77.5738, "", "", "", ""),
            HeritageSite("site_004", "Hampi (Virupaksha)", "Ancient temple", 15.3350, 76.4600, "", "", "", ""),
            HeritageSite("site_005", "Mysore Palace", "Royal heritage", 12.3051, 76.6551, "", "", "", ""),
            HeritageSite("site_006", "Belur Chennakesava", "Hoysala marvel", 13.1623, 75.8596, "", "", "", ""),
            HeritageSite("site_007", "Halebidu Hoysaleswara", "Sculptural beauty", 13.2120, 75.9942, "", "", "", ""),
            HeritageSite("site_008", "Pattadakal", "Chalukya architecture", 15.9490, 75.8164, "", "", "", ""),
            HeritageSite("site_009", "Gol Gumbaz", "Deccan wonder", 16.8301, 75.7360, "", "", "", ""),
            HeritageSite("site_010", "Shravanabelagola", "Jain pilgrimage", 12.8573, 76.4819, "", "", "", "")
        )
    }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ORIENTATION) heading = event.values[0]
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION), SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {
                    currentLat = it.latitude
                    currentLon = it.longitude
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wayfinder Radar", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = AccentGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyDeep)
            )
        },
        containerColor = NavyDeep
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Align with North to find Heritage Sites", color = TextSecondary, fontSize = 13.sp)
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // ── SONAR RADAR ──────────────────────────────────────────────
                SonarRadar(
                    heading = heading,
                    userLat = currentLat,
                    userLon = currentLon,
                    sites = sites,
                    onSiteClick = { selectedSite = it }
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Info Card
                selectedSite?.let { site ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(site.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Text(site.description, color = TextSecondary, fontSize = 14.sp)
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Button(
                                onClick = { onViewDetails(site.id) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Deep Dive into History", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                } ?: run {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Explore, contentDescription = null, tint = AccentGold.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Tap a blip to start your deep dive", color = TextSecondary, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SonarRadar(
    heading: Float,
    userLat: Double,
    userLon: Double,
    sites: List<HeritageSite>,
    onSiteClick: (HeritageSite) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    val sonarRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing))
    )
    val sonarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing))
    )
    
    val maxDistance = remember(sites, userLat, userLon) {
        sites.maxOfOrNull { calculateDistance(userLat, userLon, it.latitude, it.longitude) } ?: 500.0
    }

    Box(modifier = Modifier.size(320.dp)) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(NavyCard, NavyDeep)))
            .pointerInput(sites, userLat, userLon, heading, maxDistance) {
                detectTapGestures { tapOffset ->
                    val center = Offset(size.width.toFloat() / 2f, size.height.toFloat() / 2f)
                    val radarRadius = size.width.toFloat() / 2f
                    
                    sites.forEachIndexed { index, site ->
                        val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                        val angle = (bearing - heading + 360) % 360
                        
                        val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                        val normalizedDist = (dist / maxDistance).coerceAtMost(0.9) * radarRadius
                        
                        val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(angle.toDouble())).toFloat()
                        val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(angle.toDouble())).toFloat()
                        
                        // Hitbox: 48dp
                        val hitboxPx = 48.dp.toPx()
                        if (sqrt((tapOffset.x - blipX).pow(2) + (tapOffset.y - blipY).pow(2)) < hitboxPx / 2) {
                            onSiteClick(site)
                        }
                    }
                }
            }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radarRadius = size.width / 2f

            // Sonar Effect
            drawCircle(
                color = AccentGold.copy(alpha = sonarAlpha),
                radius = radarRadius * sonarRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // High-Contrast Rings
            for (i in 1..4) {
                drawCircle(
                    color = AccentGold.copy(alpha = 0.15f),
                    radius = radarRadius * (i / 4f),
                    center = center,
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f)))
                )
            }

            // Scatter sites 360 degrees
            rotate(degrees = -heading, pivot = center) {
                sites.forEach { site ->
                    val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                    val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                    
                    // Normalize to 90% of radius to prevent overflow
                    val normalizedDist = (dist / maxDistance).coerceAtMost(0.9) * radarRadius
                    
                    val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(bearing)).toFloat()
                    val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(bearing)).toFloat()

                    drawCircle(
                        color = AccentGold.copy(alpha = 0.8f),
                        radius = 6.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                }
            }

            // Center Marker
            drawCircle(color = Color(0xFF2196F3).copy(alpha = 0.3f), radius = 12.dp.toPx(), center = center)
            drawCircle(color = Color.White, radius = 4.dp.toPx(), center = center)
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
    val dLon = Math.toRadians(lon2 - lon1)
    val y = sin(dLon) * cos(Math.toRadians(lat2))
    val x = cos(Math.toRadians(lat1)) * sin(Math.toRadians(lat2)) - sin(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * cos(dLon)
    return (Math.toDegrees(atan2(y, x)) + 360) % 360
}
