package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.helpers.Translations
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeliveryViewModel
import androidx.compose.foundation.rememberScrollState
import kotlin.math.roundToInt

// ============================================================
// MAIN APP SCREEN - Yandex Go Style for Postal Delivery
// ============================================================

@Composable
fun MainAppScreen(viewModel: DeliveryViewModel) {
    val orders by viewModel.ordersList.collectAsStateWithLifecycle()
    val couriers by viewModel.couriersList.collectAsStateWithLifecycle()
    val drones by viewModel.dronesList.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationsList.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("home") }

    Scaffold(
        containerColor = DarkSlateBg,
        bottomBar = {
            YandexBottomNav(activeTab = activeTab, onTabSelected = { activeTab = it })
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(tween(250)) togetherWith fadeOut(tween(200))
                },
                label = "MainNav"
            ) { tab ->
                when (tab) {
                    "home" -> HomeScreen(viewModel, orders, drones, couriers)
                    "send" -> SendParcelScreen(viewModel, couriers, drones)
                    "track" -> TrackingScreen(viewModel, orders)
                    "history" -> OrderHistoryScreen(viewModel, orders)
                    "profile" -> ProfileScreen(viewModel)
                }
            }
        }
    }
}

// ============================================================
// BOTTOM NAVIGATION - Yandex Go Style
// ============================================================

@Composable
fun YandexBottomNav(activeTab: String, onTabSelected: (String) -> Unit) {
    NavigationBar(
        containerColor = DarkCardBg,
        tonalElevation = 12.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        val items = listOf(
            Triple("home", "Bosh sahifa", Icons.Default.Home),
            Triple("send", "Jo'natish", Icons.Default.Send),
            Triple("track", "Kuzatish", Icons.Default.LocationOn),
            Triple("history", "Tarix", Icons.Default.History),
            Triple("profile", "Profil", Icons.Default.Person)
        )
        items.forEach { (tag, label, icon) ->
            NavigationBarItem(
                selected = activeTab == tag,
                onClick = { onTabSelected(tag) },
                icon = {
                    Icon(icon, label,
                        tint = if (activeTab == tag) PrimaryYellow else TextGray,
                        modifier = Modifier.size(24.dp))
                },
                label = {
                    Text(label, fontSize = 10.sp,
                        color = if (activeTab == tag) PrimaryYellow else TextGray)
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = PrimaryYellow.copy(alpha = 0.12f)
                )
            )
        }
    }
}

// ============================================================
// HOME SCREEN - Dashboard with quick actions
// ============================================================

@Composable
fun HomeScreen(
    viewModel: DeliveryViewModel,
    orders: List<OrderEntity>,
    drones: List<DroneEntity>,
    couriers: List<CourierEntity>
) {
    val activeOrders = orders.filter { it.status == "Kutilmoqda" || it.status == "Etkazilmoqda" }
    val deliveredCount = orders.count { it.status == "Etib bordi" }
    val totalSpent = orders.sumOf { it.cost }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Smart Pochta",
                        color = TextWhite,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tez va ishonchli yetkazib berish",
                        color = TextGray,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PrimaryYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, "Profile", tint = DarkSlateBg)
                }
            }
        }

        // Quick Action Card (Yandex Go style "Where to?")
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Pochta jo'natmoqchimisiz?",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            icon = Icons.Default.Send,
                            label = "Jo'natish",
                            color = PrimaryYellow,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.Inventory,
                            label = "Qabul",
                            color = AccentBlue,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionButton(
                            icon = Icons.Default.Calculate,
                            label = "Narx",
                            color = AccentGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Statistics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("Faol", "${activeOrders.size}", AccentBlue, Modifier.weight(1f))
                StatCard("Yetkazilgan", "$deliveredCount", AccentGreen, Modifier.weight(1f))
                StatCard("Jami", "${(totalSpent / 1000).roundToInt()}K", PrimaryYellow, Modifier.weight(1f))
            }
        }

        // Active Orders Section
        if (activeOrders.isNotEmpty()) {
            item {
                Text(
                    "Faol jo'natmalar",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            items(activeOrders.take(3)) { order ->
                ActiveOrderCard(order)
            }
        }

        // Weather Status
        item {
            WeatherStatusCard(viewModel)
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
fun QuickActionButton(icon: ImageVector, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = color, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, color = TextGray, fontSize = 11.sp)
        }
    }
}

@Composable
fun ActiveOrderCard(order: OrderEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        when (order.status) {
                            "Etkazilmoqda" -> AccentBlue.copy(alpha = 0.15f)
                            "Kutilmoqda" -> PrimaryYellow.copy(alpha = 0.15f)
                            else -> AccentGreen.copy(alpha = 0.15f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (order.status) {
                        "Etkazilmoqda" -> Icons.Default.LocalShipping
                        "Kutilmoqda" -> Icons.Default.Schedule
                        else -> Icons.Default.CheckCircle
                    },
                    contentDescription = order.status,
                    tint = when (order.status) {
                        "Etkazilmoqda" -> AccentBlue
                        "Kutilmoqda" -> PrimaryYellow
                        else -> AccentGreen
                    },
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "#${order.id} • ${order.parcelType}",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${order.senderAddress} → ${order.receiverAddress}",
                    color = TextGray,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(order.status, color = AccentBlue, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Text("${order.etaMinutes} min", color = TextGray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun WeatherStatusCard(viewModel: DeliveryViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Cloud,
                "Weather",
                tint = AccentBlue,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Ob-havo holati", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    "${viewModel.weatherTemp}°C • Shamol: ${viewModel.weatherWindSpeed} m/s",
                    color = TextGray, fontSize = 12.sp
                )
            }
            val warning = viewModel.getDroneWarningDetails()
            if (warning != null) {
                Icon(Icons.Default.Warning, "Warning", tint = PrimaryOrange, modifier = Modifier.size(20.dp))
            } else {
                Text("Normal", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ============================================================
// SEND PARCEL SCREEN - Yandex Go style address input
// ============================================================

@Composable
fun SendParcelScreen(
    viewModel: DeliveryViewModel,
    couriers: List<CourierEntity>,
    drones: List<DroneEntity>
) {
    val context = LocalContext.current
    var senderAddress by remember { mutableStateOf("") }
    var receiverAddress by remember { mutableStateOf("") }
    var senderLat by remember { mutableStateOf(0.0) }
    var senderLng by remember { mutableStateOf(0.0) }
    var receiverLat by remember { mutableStateOf(0.0) }
    var receiverLng by remember { mutableStateOf(0.0) }
    var parcelType by remember { mutableStateOf("Posilka") }
    var weight by remember { mutableStateOf("1.0") }
    var priority by remember { mutableStateOf("Oddiy") }
    var transportType by remember { mutableStateOf("Standart Dron") }
    var showPriceCalc by remember { mutableStateOf(false) }
    var showMapForSender by remember { mutableStateOf(false) }
    var showMapForReceiver by remember { mutableStateOf(false) }

    // Auto-calculate distance from GPS points
    val distance = remember(senderLat, senderLng, receiverLat, receiverLng) {
        if (senderLat != 0.0 && receiverLat != 0.0) {
            String.format("%.1f", calculateDistanceKm(senderLat, senderLng, receiverLat, receiverLng))
        } else "5.0"
    }

    val basePrice = (distance.toDoubleOrNull() ?: 5.0) * 3500.0
    val finalPrice = viewModel.calculateFinalPrice(basePrice, transportType)
    val eta = viewModel.calculateEta(distance.toDoubleOrNull() ?: 5.0, transportType)

    // Show map picker
    if (showMapForSender) {
        MapPickerScreen(
            title = "Jo'natuvchi manzilini tanlang",
            onLocationPicked = { lat, lng, addr ->
                senderLat = lat; senderLng = lng; senderAddress = addr
                showMapForSender = false
            },
            onDismiss = { showMapForSender = false }
        )
        return
    }
    if (showMapForReceiver) {
        MapPickerScreen(
            title = "Qabul qiluvchi manzilini tanlang",
            onLocationPicked = { lat, lng, addr ->
                receiverLat = lat; receiverLng = lng; receiverAddress = addr
                showMapForReceiver = false
            },
            onDismiss = { showMapForReceiver = false }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Text(
                "Pochta jo'natish",
                color = TextWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text("Manzillarni kiriting va jo'natma turini tanlang", color = TextGray, fontSize = 13.sp)
        }

        // Address Input Card (Yandex Go style with map)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // From address
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RadioButtonChecked, "From", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (senderAddress.isNotEmpty()) senderAddress else "Qayerdan?",
                            color = if (senderAddress.isNotEmpty()) TextWhite else TextGray,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f).clickable { showMapForSender = true }
                        )
                        IconButton(onClick = { showMapForSender = true }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Map, "Map", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Dotted line connector
                    Box(
                        modifier = Modifier
                            .padding(start = 9.dp)
                            .width(2.dp)
                            .height(20.dp)
                            .background(BorderGray)
                    )

                    // To address
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, "To", tint = AccentGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (receiverAddress.isNotEmpty()) receiverAddress else "Qayerga?",
                            color = if (receiverAddress.isNotEmpty()) TextWhite else TextGray,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f).clickable { showMapForReceiver = true }
                        )
                        IconButton(onClick = { showMapForReceiver = true }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Map, "Map", tint = AccentGreen, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Distance display
                    if (senderLat != 0.0 && receiverLat != 0.0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AccentBlue.copy(alpha = 0.1f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Straighten, "Dist", tint = AccentBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Masofa: $distance km", color = AccentBlue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Parcel details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Jo'natma tafsilotlari", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

                    // Parcel type chips
                    Text("Turi:", color = TextGray, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Hujjat", "Posilka", "Tibbiy", "Katta yuk").forEach { type ->
                            FilterChip(
                                selected = parcelType == type,
                                onClick = { parcelType = type },
                                label = { Text(type, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryYellow,
                                    selectedLabelColor = DarkSlateBg
                                )
                            )
                        }
                    }

                    // Weight input
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Og'irligi (kg)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryYellow,
                            unfocusedBorderColor = BorderGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedLabelColor = PrimaryYellow,
                            unfocusedLabelColor = TextGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Priority
                    Text("Ustuvorlik:", color = TextGray, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Oddiy", "Tezkor", "Favqulodda").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when(p) {
                                        "Favqulodda" -> AccentRed
                                        "Tezkor" -> AccentBlue
                                        else -> AccentGreen
                                    },
                                    selectedLabelColor = TextWhite
                                )
                            )
                        }
                    }

                    // Transport type
                    Text("Transport:", color = TextGray, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Kuryer", "Standart Dron", "Premium Dron", "Elektr transport").forEach { t ->
                            FilterChip(
                                selected = transportType == t,
                                onClick = { transportType = t },
                                label = { Text(t, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryYellow,
                                    selectedLabelColor = DarkSlateBg
                                )
                            )
                        }
                    }

                    // Distance auto-calculated from map
                }
            }
        }

        // Price Calculator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryYellow.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PrimaryYellow.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Narx kalkulyatsiyasi", color = PrimaryYellow, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Default.Calculate, "Calc", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Bazaviy narx:", color = TextGray, fontSize = 13.sp)
                        Text("${basePrice.roundToInt()} UZS", color = TextWhite, fontSize = 13.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Transport + ob-havo:", color = TextGray, fontSize = 13.sp)
                        Text("${(finalPrice - basePrice).roundToInt()} UZS", color = TextWhite, fontSize = 13.sp)
                    }
                    HorizontalDivider(color = BorderGray, modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Jami:", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${finalPrice.roundToInt()} UZS", color = PrimaryYellow, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Taxminiy vaqt: $eta daqiqa", color = AccentGreen, fontSize = 12.sp)
                }
            }
        }

        // Send button
        item {
            Button(
                onClick = {
                    if (senderAddress.isNotBlank() && receiverAddress.isNotBlank()) {
                        viewModel.createNewOrder(
                            sender = senderAddress,
                            receiver = receiverAddress,
                            type = parcelType,
                            weight = weight.toDoubleOrNull() ?: 1.0,
                            volume = "30x20x15",
                            priority = priority,
                            insurance = false,
                            transport = transportType,
                            distanceKm = distance.toDoubleOrNull() ?: 5.0,
                            basePrice = basePrice,
                            paymentProvider = "Click"
                        )
                        Toast.makeText(context, "Jo'natma yaratildi!", Toast.LENGTH_SHORT).show()
                        senderAddress = ""
                        receiverAddress = ""
                    } else {
                        Toast.makeText(context, "Manzillarni kiriting!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Send, "Send", tint = DarkSlateBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Jo'natish — ${finalPrice.roundToInt()} UZS",
                    color = DarkSlateBg,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun AddressInputRow(
    icon: ImageVector,
    iconColor: Color,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, placeholder, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextGray, fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            ),
            singleLine = true
        )
    }
}

// ============================================================
// TRACKING SCREEN - Real-time parcel tracking (Yandex Go map style)
// ============================================================

@Composable
fun TrackingScreen(viewModel: DeliveryViewModel, orders: List<OrderEntity>) {
    val activeOrder = viewModel.activeTrackingOrder.value
    val progress = viewModel.simTrackingProgress
    val battery = viewModel.simDroneBattery
    val latLng = viewModel.simLatLng.value
    val logs = viewModel.simLogList.value

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Text("Jonli kuzatish", color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Jo'natmangiz harakatini real vaqtda kuzating", color = TextGray, fontSize = 13.sp)
        }

        // Map simulation card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1B3A4B), Color(0xFF0D1B2A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Simulated map with route line
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Map,
                            "Map",
                            tint = AccentBlue.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "GPS: ${String.format("%.4f", latLng.first)}, ${String.format("%.4f", latLng.second)}",
                            color = AccentBlue,
                            fontSize = 12.sp
                        )
                        if (activeOrder != null) {
                            Text(
                                "${activeOrder.senderAddress} → ${activeOrder.receiverAddress}",
                                color = TextGray,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }

                    // Animated pulse dot
                    if (activeOrder?.status == "Etkazilmoqda") {
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val alpha by infiniteTransition.animateFloat(
                            initialValue = 0.3f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulseAlpha"
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(x = ((progress * 200) - 100).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(PrimaryYellow.copy(alpha = alpha))
                        )
                    }
                }
            }
        }

        // Progress bar
        if (activeOrder != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Yetkazish jarayoni", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${(progress * 100).roundToInt()}%", color = PrimaryYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryYellow,
                            trackColor = BorderGray
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Info row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            InfoChip(Icons.Default.Timer, "${activeOrder.etaMinutes} min", TextGray)
                            InfoChip(Icons.Default.Speed, "${activeOrder.distanceKm} km", TextGray)
                            if (activeOrder.transportType.contains("Dron")) {
                                InfoChip(Icons.Default.BatteryChargingFull, "$battery%", 
                                    if (battery > 30) AccentGreen else AccentRed)
                            }
                            InfoChip(Icons.Default.LocalShipping, activeOrder.transportType, AccentBlue)
                        }
                    }
                }
            }

            // Tracking log
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Telemetriya jurnali", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(10.dp))
                        logs.takeLast(5).forEach { log ->
                            Text(
                                log,
                                color = AccentGreen,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Select order to track
        if (activeOrder == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Search, "No order", tint = TextGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Kuzatish uchun buyurtma tanlang", color = TextGray, fontSize = 14.sp)
                    }
                }
            }
        }

        // Trackable orders list
        val trackableOrders = orders.filter { it.status != "Etib bordi" && it.status != "Bekor qilindi" }
        if (trackableOrders.isNotEmpty()) {
            item {
                Text("Buyurtmalarni tanlang", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            items(trackableOrders) { order ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectActiveOrderForTracking(order) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (activeOrder?.id == order.id) PrimaryYellow.copy(alpha = 0.1f) else DarkCardBg
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory2, "Order", tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${order.id} - ${order.parcelType}", color = TextWhite, fontSize = 13.sp)
                            Text(order.receiverAddress, color = TextGray, fontSize = 11.sp, maxLines = 1)
                        }
                        Text(order.status, color = AccentBlue, fontSize = 11.sp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun InfoChip(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, text, tint = color, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, color = color, fontSize = 11.sp)
    }
}

// ============================================================
// ORDER HISTORY SCREEN
// ============================================================

@Composable
fun OrderHistoryScreen(viewModel: DeliveryViewModel, orders: List<OrderEntity>) {
    var filterStatus by remember { mutableStateOf("Barchasi") }
    val filteredOrders = if (filterStatus == "Barchasi") orders
        else orders.filter { it.status == filterStatus }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        item {
            Text("Buyurtma tarixi", color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Barcha jo'natmalaringiz", color = TextGray, fontSize = 13.sp)
        }

        // Filter chips
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Barchasi", "Kutilmoqda", "Etkazilmoqda", "Etib bordi", "Bekor qilindi").forEach { status ->
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text(status, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryYellow,
                            selectedLabelColor = DarkSlateBg
                        )
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Inbox, "Empty", tint = TextGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Hozircha buyurtmalar yo'q", color = TextGray, fontSize = 14.sp)
                    }
                }
            }
        }

        items(filteredOrders) { order ->
            HistoryOrderCard(order, viewModel)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun HistoryOrderCard(order: OrderEntity, viewModel: DeliveryViewModel) {
    val statusColor = when (order.status) {
        "Etib bordi" -> AccentGreen
        "Etkazilmoqda" -> AccentBlue
        "Kutilmoqda" -> PrimaryYellow
        "Bekor qilindi" -> AccentRed
        else -> TextGray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "#${order.id} • ${order.parcelType}",
                        color = TextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(order.status, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${order.senderAddress}", color = TextGray, fontSize = 12.sp)
                    Text("→ ${order.receiverAddress}", color = TextGray, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${order.cost.roundToInt()} UZS", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("${order.distanceKm} km • ${order.transportType}", color = TextGray, fontSize = 11.sp)
                }
            }
        }
    }
}

// ============================================================
// PROFILE SCREEN
// ============================================================

@Composable
fun ProfileScreen(viewModel: DeliveryViewModel) {
    val users by viewModel.usersList.collectAsStateWithLifecycle()
    val user = users.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { Spacer(modifier = Modifier.height(32.dp)) }

        // Avatar
        item {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PrimaryYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, "Avatar", tint = DarkSlateBg, modifier = Modifier.size(40.dp))
            }
        }

        item {
            Text(
                user?.name ?: "Foydalanuvchi",
                color = TextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(user?.email ?: "", color = TextGray, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        // Balance card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryYellow.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PrimaryYellow.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, "Balance", tint = PrimaryYellow, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Balans", color = TextGray, fontSize = 12.sp)
                        Text(
                            "${(user?.balance ?: 0.0).roundToInt()} UZS",
                            color = PrimaryYellow,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCardBg),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column {
                    ProfileMenuItem(Icons.Default.Language, "Til", viewModel.currentLanguage) {
                        viewModel.currentLanguage = when(viewModel.currentLanguage) {
                            "UZ" -> "RU"
                            "RU" -> "EN"
                            else -> "UZ"
                        }
                    }
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuItem(Icons.Default.DarkMode, "Qorong'u rejim", if (viewModel.isDarkMode) "Yoqilgan" else "O'chirilgan") {
                        viewModel.isDarkMode = !viewModel.isDarkMode
                    }
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuItem(Icons.Default.Notifications, "Bildirishnomalar", "Yoqilgan") {}
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuItem(Icons.Default.Security, "Xavfsizlik", "Face ID") {}
                    HorizontalDivider(color = BorderGray)
                    ProfileMenuItem(Icons.Default.HelpOutline, "Yordam", "") {}
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, title, tint = TextGray, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = TextWhite, fontSize = 14.sp, modifier = Modifier.weight(1f))
        if (subtitle.isNotEmpty()) {
            Text(subtitle, color = TextGray, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(Icons.Default.ChevronRight, "Go", tint = TextGray, modifier = Modifier.size(18.dp))
    }
}
