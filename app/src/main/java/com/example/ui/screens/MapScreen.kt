package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.theme.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import kotlin.math.*

// ============================================================
// MAP PICKER SCREEN - Pick sender/receiver location on map
// ============================================================

@Composable
fun MapPickerScreen(
    title: String,
    initialLat: Double = 41.5533,
    initialLng: Double = 60.6317,
    onLocationPicked: (lat: Double, lng: Double, address: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedLat by remember { mutableStateOf(initialLat) }
    var selectedLng by remember { mutableStateOf(initialLng) }
    var addressText by remember { mutableStateOf("Xaritada joyni tanlang") }

    // Urganch real landmarks for reverse geocoding simulation
    val urgenchLandmarks = listOf(
        Triple(41.5533, 60.6317, "Urganch sh., Markaz"),
        Triple(41.5567, 60.6412, "Urganch sh., Al-Xorazmiy ko'chasi"),
        Triple(41.5510, 60.6280, "Urganch sh., Mustaqillik ko'chasi"),
        Triple(41.5580, 60.6350, "Urganch sh., Pahlavon Mahmud ko'chasi"),
        Triple(41.5495, 60.6340, "Urganch sh., Amir Temur ko'chasi"),
        Triple(41.5550, 60.6250, "Urganch sh., Navoiy ko'chasi"),
        Triple(41.5600, 60.6400, "Urganch sh., Yangi hayot MFY"),
        Triple(41.5470, 60.6290, "Urganch sh., Tinchlik MFY"),
        Triple(41.5620, 60.6300, "Urganch sh., Bog'ishamol MFY"),
        Triple(41.5450, 60.6370, "Urganch sh., Xonqa yo'li")
    )

    fun reverseGeocode(lat: Double, lng: Double): String {
        // Find nearest landmark
        var nearest = urgenchLandmarks[0]
        var minDist = Double.MAX_VALUE
        for (lm in urgenchLandmarks) {
            val d = sqrt((lat - lm.first).pow(2) + (lng - lm.second).pow(2))
            if (d < minDist) { minDist = d; nearest = lm }
        }
        return nearest.third
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // OSM Map
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                Configuration.getInstance().userAgentValue = ctx.packageName
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(15.0)
                    controller.setCenter(GeoPoint(initialLat, initialLng))

                    // Add center marker
                    val marker = Marker(this)
                    marker.position = GeoPoint(initialLat, initialLng)
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = "Tanlangan joy"
                    overlays.add(marker)

                    // Map click listener
                    setOnTouchListener { _, _ -> false }
                }
            },
            update = { mapView ->
                mapView.overlays.clear()
                val marker = Marker(mapView)
                marker.position = GeoPoint(selectedLat, selectedLng)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marker.title = addressText
                mapView.overlays.add(marker)
                mapView.invalidate()

                // Listen for map center changes
                val center = mapView.mapCenter
                if (center.latitude != 0.0) {
                    selectedLat = center.latitude
                    selectedLng = center.longitude
                    addressText = reverseGeocode(selectedLat, selectedLng)
                }
            }
        )

        // Top bar overlay
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .statusBarsPadding()
                .align(Alignment.TopCenter),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = PrimaryYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(addressText, color = TextGray, fontSize = 12.sp)
                }
            }
        }

        // Center pin indicator
        Icon(
            Icons.Default.LocationOn,
            "Pin",
            tint = PrimaryYellow,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.Center)
                .offset(y = (-24).dp)
        )

        // Bottom confirm button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, "Location", tint = AccentGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(addressText, color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "GPS: ${String.format("%.4f", selectedLat)}, ${String.format("%.4f", selectedLng)}",
                    color = TextGray, fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onLocationPicked(selectedLat, selectedLng, addressText) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Check, "Confirm", tint = DarkSlateBg)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tasdiqlash", color = DarkSlateBg, fontWeight = FontWeight.Bold)
                }
            }
        }

        // GPS button
        FloatingActionButton(
            onClick = {
                // Get current GPS location
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    val lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    if (lastKnown != null) {
                        selectedLat = lastKnown.latitude
                        selectedLng = lastKnown.longitude
                        addressText = reverseGeocode(selectedLat, selectedLng)
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 180.dp),
            containerColor = DarkCardBg,
            contentColor = AccentBlue
        ) {
            Icon(Icons.Default.MyLocation, "GPS")
        }
    }
}

// Calculate distance between two GPS points in km
fun calculateDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val R = 6371.0 // Earth radius km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c
}
