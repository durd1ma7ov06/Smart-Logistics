package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeliveryViewModel
import kotlin.math.roundToInt

// ============================================================
// ADMIN PANEL - Full control dashboard
// ============================================================

@Composable
fun AdminPanelScreen(viewModel: DeliveryViewModel, onLogout: () -> Unit) {
    val orders by viewModel.ordersList.collectAsStateWithLifecycle()
    val users by viewModel.usersList.collectAsStateWithLifecycle()
    val couriers by viewModel.couriersList.collectAsStateWithLifecycle()
    val drones by viewModel.dronesList.collectAsStateWithLifecycle()
    val payments by viewModel.paymentsList.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("overview") }

    Scaffold(
        containerColor = DarkSlateBg,
        topBar = { AdminTopBar(viewModel, onLogout) },
        bottomBar = {
            NavigationBar(containerColor = DarkCardBg) {
                listOf(
                    Triple("overview", "Umumiy", Icons.Default.Dashboard),
                    Triple("orders", "Buyurtmalar", Icons.Default.Inventory),
                    Triple("users", "Mijozlar", Icons.Default.People),
                    Triple("fleet", "Transport", Icons.Default.Flight)
                ).forEach { (tag, label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == tag,
                        onClick = { activeTab = tag },
                        icon = { Icon(icon, label, tint = if (activeTab == tag) PrimaryYellow else TextGray) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        when (activeTab) {
            "overview" -> AdminOverview(orders, users, couriers, drones, payments, Modifier.padding(padding))
            "orders" -> AdminOrders(viewModel, orders, Modifier.padding(padding))
            "users" -> AdminUsers(users, couriers, Modifier.padding(padding))
            "fleet" -> AdminFleet(drones, couriers, Modifier.padding(padding))
        }
    }
}

@Composable
fun AdminTopBar(viewModel: DeliveryViewModel, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(AccentRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AdminPanelSettings, "Admin", tint = TextWhite, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Admin Panel", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("To'liq boshqaruv", color = TextGray, fontSize = 11.sp)
            }
        }
        IconButton(onClick = onLogout) {
            Icon(Icons.Default.Logout, "Logout", tint = AccentRed)
        }
    }
}

@Composable
fun AdminOverview(
    orders: List<OrderEntity>, users: List<UserEntity>,
    couriers: List<CourierEntity>, drones: List<DroneEntity>,
    payments: List<PaymentEntity>, modifier: Modifier
) {
    val totalRevenue = payments.filter { it.status == "To'landi" }.sumOf { it.amount }
    val activeOrders = orders.count { it.status == "Etkazilmoqda" }
    val pendingOrders = orders.count { it.status == "Kutilmoqda" }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // Revenue card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PrimaryYellow.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PrimaryYellow.copy(alpha = 0.3f))
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, "Revenue", tint = PrimaryYellow, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Jami daromad", color = TextGray, fontSize = 12.sp)
                        Text("${(totalRevenue / 1000).roundToInt()} 000 UZS", color = PrimaryYellow, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Stats grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminStatCard("Buyurtmalar", "${orders.size}", AccentBlue, Icons.Default.Inventory, Modifier.weight(1f))
                AdminStatCard("Faol", "$activeOrders", AccentGreen, Icons.Default.LocalShipping, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminStatCard("Kutilmoqda", "$pendingOrders", PrimaryYellow, Icons.Default.Schedule, Modifier.weight(1f))
                AdminStatCard("Dronlar", "${drones.size}", AccentBlue, Icons.Default.Flight, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminStatCard("Kuryerlar", "${couriers.size}", AccentGreen, Icons.Default.People, Modifier.weight(1f))
                AdminStatCard("Mijozlar", "${users.size}", PrimaryOrange, Icons.Default.PersonAdd, Modifier.weight(1f))
            }
        }

        // Recent orders
        item {
            Text("Oxirgi buyurtmalar", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        items(orders.takeLast(5).reversed()) { order ->
            AdminOrderRow(order)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun AdminStatCard(label: String, value: String, color: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, label, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(value, color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(label, color = TextGray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AdminOrderRow(order: OrderEntity) {
    val statusColor = when (order.status) {
        "Etib bordi" -> AccentGreen
        "Etkazilmoqda" -> AccentBlue
        "Kutilmoqda" -> PrimaryYellow
        else -> AccentRed
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("#${order.id} ${order.parcelType}", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("${order.senderAddress} → ${order.receiverAddress}", color = TextGray, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(order.status, color = statusColor, fontSize = 11.sp)
                Text("${order.cost.toInt()} UZS", color = TextGray, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun AdminOrders(viewModel: DeliveryViewModel, orders: List<OrderEntity>, modifier: Modifier) {
    var filter by remember { mutableStateOf("Barchasi") }
    val filtered = if (filter == "Barchasi") orders else orders.filter { it.status == filter }

    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Barcha buyurtmalar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Barchasi", "Kutilmoqda", "Etkazilmoqda", "Etib bordi", "Bekor qilindi").forEach { s ->
                    FilterChip(selected = filter == s, onClick = { filter = s }, label = { Text(s, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PrimaryYellow, selectedLabelColor = DarkSlateBg))
                }
            }
        }
        items(filtered) { order ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("#${order.id} • ${order.parcelType}", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(order.status, color = when(order.status) { "Etib bordi" -> AccentGreen; "Etkazilmoqda" -> AccentBlue; else -> PrimaryYellow }, fontSize = 11.sp)
                    }
                    Text("${order.senderAddress} → ${order.receiverAddress}", color = TextGray, fontSize = 11.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${order.distanceKm}km • ${order.transportType}", color = TextGray, fontSize = 11.sp)
                        Text("${order.cost.toInt()} UZS", color = PrimaryYellow, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (order.status == "Kutilmoqda") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { viewModel.updateOrderState(order.id, "Etkazilmoqda") },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text("Qabul", fontSize = 11.sp, color = TextWhite) }
                            Button(onClick = { viewModel.updateOrderState(order.id, "Bekor qilindi") },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
                                shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text("Bekor", fontSize = 11.sp, color = TextWhite) }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun AdminUsers(users: List<UserEntity>, couriers: List<CourierEntity>, modifier: Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { Text("Foydalanuvchilar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        items(users) { user ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(PrimaryYellow.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, user.name, tint = PrimaryYellow, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(user.phone, color = TextGray, fontSize = 11.sp)
                    }
                    Text("${user.balance.toInt()} UZS", color = AccentGreen, fontSize = 11.sp)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item { Text("Kuryerlar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        items(couriers) { c ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(AccentBlue.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.DeliveryDining, c.name, tint = AccentBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("${c.vehicleType} • ${c.status}", color = TextGray, fontSize = 11.sp)
                    }
                    Text("★ ${c.rating}", color = PrimaryYellow, fontSize = 12.sp)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun AdminFleet(drones: List<DroneEntity>, couriers: List<CourierEntity>, modifier: Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item { Text("Dron floti", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        items(drones) { drone ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(AccentBlue.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Flight, drone.name, tint = AccentBlue, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(drone.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("${drone.droneType} • ${drone.status}", color = TextGray, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${drone.batteryPercent}%", color = if (drone.batteryPercent > 30) AccentGreen else AccentRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("${drone.rangeKm} km", color = TextGray, fontSize = 10.sp)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
