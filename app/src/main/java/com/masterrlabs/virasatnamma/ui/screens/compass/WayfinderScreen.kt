package com.masterrlabs.virasatnamma.ui.screens.compass

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    
    val sites = remember {
        listOf(
            HeritageSite("site_001", "Bangalore Palace", "Royal residence", 12.9988, 77.5921, "", "", "", "Near main gate"),
            HeritageSite("site_002", "Vidhana Soudha", "Legislative house", 12.9796, 77.5912, "", "", "", "Check north wing"),
            HeritageSite("site_003", "Tipu Sultan Palace", "Summer residence", 12.9593, 77.5738, "", "", "", "Next to elephant pillar")
        )
    }

    // Heading Sensor
    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ORIENTATION) {
                    heading = event.values[0]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION), SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    // Location updates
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

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).build()
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.requestLocationUpdates(req, locationCallback, null)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).build()
            fusedLocationClient.requestLocationUpdates(req, locationCallback, null)
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    DisposableEffect(Unit) {
        onDispose { fusedLocationClient.removeLocationUpdates(locationCallback) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Heritage Radar", color = TextPrimary) },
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
                Text("Align with the North to discover sites", color = TextSecondary, fontSize = 14.sp)
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // ── Heritage Radar ──────────────────────────────────────────
                HeritageRadar(
                    heading = heading,
                    userLat = currentLat,
                    userLon = currentLon,
                    sites = sites,
                    onSiteClick = { selectedSite = it }
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentGold)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Current Position", style = MaterialTheme.typography.labelSmall, color = AccentGold)
                            Text("${String.format("%.4f", currentLat)}, ${String.format("%.4f", currentLon)}", color = TextPrimary)
                        }
                    }
                }
            }

            // ── Site Popup Overlay ──────────────────────────────────────────
            selectedSite?.let { site ->
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AccentGold)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(site.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(onClick = { selectedSite = null }) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = AccentGold)
                            }
                        }
                        Text(site.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        val d = calculateDistance(currentLat, currentLon, site.latitude, site.longitude)
                        Text("Travel: ${String.format("%.2f km", d * 1.4)}", color = AccentGold, fontWeight = FontWeight.Bold)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = { onViewDetails(site.id) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = NavyDeep),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("View Details")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeritageRadar(
    heading: Float,
    userLat: Double,
    userLon: Double,
    sites: List<HeritageSite>,
    onSiteClick: (HeritageSite) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // Sonar Sweep Animation
    val sonarRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing))
    )
    val sonarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing))
    )
    
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse)
    )

    val maxDistance = remember(sites, userLat, userLon) {
        sites.maxOfOrNull { calculateDistance(userLat, userLon, it.latitude, it.longitude) } ?: 5.0
    }

    Box(modifier = Modifier.size(300.dp)) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(NavyCard, NavyDeep)))
            .pointerInput(sites, userLat, userLon, heading, maxDistance) {
                detectTapGestures { tapOffset ->
                    val center = Offset(size.width.toFloat() / 2f, size.height.toFloat() / 2f)
                    val radarRadius = size.width.toFloat() / 2f
                    
                    sites.forEach { site ->
                        val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                        val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                        
                        // Interaction Check: Calculate blip pos relative to heading rotation
                        val relativeAngle = bearing - heading
                        val normalizedDist = (dist / maxDistance).coerceAtMost(1.0) * radarRadius
                        
                        val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(relativeAngle.toDouble())).toFloat()
                        val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(relativeAngle.toDouble())).toFloat()
                        
                        val touchRadius = 28.dp.toPx() // Expanded detection radius
                        if (sqrt((tapOffset.x - blipX).pow(2) + (tapOffset.y - blipY).pow(2)) < touchRadius) {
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

            // FIX: Rotation Pivot - Exact center
            rotate(degrees = -heading, pivot = center) {
                // Draw Rings
                for (i in 1..3) {
                    drawCircle(
                        color = AccentGold.copy(alpha = 0.15f),
                        radius = radarRadius * (i / 3f),
                        center = center,
                        style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                    )
                }

                // Draw Blips
                sites.forEach { site ->
                    val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                    val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                    val normalizedDist = (dist / maxDistance).coerceAtMost(1.0) * radarRadius
                    
                    val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(bearing)).toFloat()
                    val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(bearing)).toFloat()

                    drawCircle(
                        color = AccentGold.copy(alpha = pulseAlpha),
                        radius = 8.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                    drawCircle(
                        color = AccentGold,
                        radius = 4.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                }
            }

            // ── Current Position Marker (Pulsing Blue Dot) ──────────────
            drawCircle(
                color = Color(0xFF2196F3).copy(alpha = pulseAlpha),
                radius = 12.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = center
            )
            
            // Heading Arrow
            val arrowPath = Path().apply {
                moveTo(center.x, center.y - 15.dp.toPx())
                lineTo(center.x - 6.dp.toPx(), center.y - 8.dp.toPx())
                lineTo(center.x + 6.dp.toPx(), center.y - 8.dp.toPx())
                close()
            }
            drawPath(path = arrowPath, color = Color(0xFF2196F3))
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
    val y = sin(Math.toRadians(lon2 - lon1)) * cos(Math.toRadians(lat2))
    val x = cos(Math.toRadians(lat1)) * sin(Math.toRadians(lat2)) - sin(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * cos(Math.toRadians(lon2 - lon1))
    return Math.toDegrees(atan2(y, x))
}
