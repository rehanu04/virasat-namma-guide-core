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
    
    val sites = remember {
        listOf(
            HeritageSite("site_001", "Bangalore Palace", "Royal residence", 12.9988, 77.5921, "", "", "", "Near main gate"),
            HeritageSite("site_002", "Vidhana Soudha", "Legislative house", 12.9796, 77.5912, "", "", "", "Check north wing"),
            HeritageSite("site_003", "Tipu Sultan Palace", "Summer residence", 12.9593, 77.5738, "", "", "", "Next to elephant pillar")
        )
    }

    // Sensors & Location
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
                title = { Text("Heritage Radar", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                
                // ── Flagship Radar ──────────────────────────────────────────
                HeritageRadar(
                    heading = heading,
                    userLat = currentLat,
                    userLon = currentLon,
                    sites = sites,
                    onSiteClick = { selectedSite = it }
                )
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // ── Info Panel (Dynamic Site/Current status) ────────────────
                SelectedSitePanel(
                    site = selectedSite,
                    onClear = { selectedSite = null },
                    onNavigate = { site -> onViewDetails(site.id) }
                )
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
    
    val sonarRadius by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing))
    )
    val sonarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing))
    )
    
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse)
    )

    val maxDistance = remember(sites, userLat, userLon) {
        sites.maxOfOrNull { calculateDistance(userLat, userLon, it.latitude, it.longitude) } ?: 5.0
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
                    
                    sites.forEach { site ->
                        val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                        val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                        
                        // Angle relative to heading
                        val relativeAngle = bearing - heading
                        val normalizedDist = (dist / maxDistance).coerceAtMost(1.0) * radarRadius
                        
                        val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(relativeAngle.toDouble())).toFloat()
                        val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(relativeAngle.toDouble())).toFloat()
                        
                        // Hitbox: 48dp as requested
                        val touchRadius = 48.dp.toPx() 
                        if (sqrt((tapOffset.x - blipX).pow(2) + (tapOffset.y - blipY).pow(2)) < touchRadius) {
                            onSiteClick(site)
                        }
                    }
                }
            }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radarRadius = size.width / 2f

            // Sonar Sweep
            drawCircle(
                color = AccentGold.copy(alpha = sonarAlpha),
                radius = radarRadius * sonarRadius,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // Rotation Pivot: Exact center fixed
            rotate(degrees = -heading, pivot = center) {
                // High-Contrast Rings
                for (i in 1..3) {
                    drawCircle(
                        color = AccentGold.copy(alpha = 0.3f),
                        radius = radarRadius * (i / 3f),
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f)))
                    )
                }

                // Precision Blips
                sites.forEach { site ->
                    val bearing = calculateBearing(userLat, userLon, site.latitude, site.longitude)
                    val dist = calculateDistance(userLat, userLon, site.latitude, site.longitude)
                    val normalizedDist = (dist / maxDistance).coerceAtMost(1.0) * radarRadius
                    
                    val blipX = center.x + normalizedDist.toFloat() * sin(Math.toRadians(bearing)).toFloat()
                    val blipY = center.y - normalizedDist.toFloat() * cos(Math.toRadians(bearing)).toFloat()

                    drawCircle(
                        color = AccentGold.copy(alpha = pulseAlpha),
                        radius = 10.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(blipX, blipY)
                    )
                }
            }

            // Current Position: Pulsing Blue Dot
            drawCircle(
                color = Color(0xFF2196F3).copy(alpha = pulseAlpha),
                radius = 14.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = center
            )
            
            // Heading Marker
            val arrowPath = Path().apply {
                moveTo(center.x, center.y - 18.dp.toPx())
                lineTo(center.x - 7.dp.toPx(), center.y - 10.dp.toPx())
                lineTo(center.x + 7.dp.toPx(), center.y - 10.dp.toPx())
                close()
            }
            drawPath(path = arrowPath, color = Color(0xFF2196F3))
        }
    }
}

@Composable
fun SelectedSitePanel(
    site: HeritageSite?,
    onClear: () -> Unit,
    onNavigate: (HeritageSite) -> Unit
) {
    if (site != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, Terracotta),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(site.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Heritage Site Locked", color = AccentGold, fontSize = 12.sp)
                    }
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = AccentGold)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentGold, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Approx. 1.4km away (Road)", color = TextSecondary, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = { onNavigate(site) },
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
    } else {
        // Idle State
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Explore, contentDescription = null, tint = AccentGold.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.width(16.dp))
                Text("Tap a golden blip to reveal heritage data", color = TextSecondary, fontSize = 14.sp)
            }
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
    var bearing = Math.toDegrees(atan2(y, x))
    return (bearing + 360) % 360
}
