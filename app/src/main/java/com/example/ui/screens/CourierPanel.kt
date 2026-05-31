package com.example.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.DeliveryViewModel

// ============================================================
// COURIER/DRIVER PANEL - For delivery personnel
// ============================================================

@Composable
fun CourierPanelScreen(viewModel: DeliveryViewModel, onLogout: () -> Unit) {
    val orders by viewModel.ordersList.collectAsStateWithLifecycle()
    var activeTab by remember { mutableStateOf("available") }

    val availableOrders = orders.filter { it.status == "Kutilmoqda" }
    val myOrders = orders.filter { it.status == "Etkazilmoqda" }
    val completedOrders = orders.filter { it.status == "Etib bordi" }

    Scaffold(
        containerColor = DarkSlateBg,
        topBar = {
            CourierTopBar(viewModel, onLogout)
        },
        bottomBar = {
            NavigationBar(containerColor = DarkCardBg) {
                NavigationBarItem(
                    selected = activeTab == "available",
                    onClick = { activeTab = "available" },
                    icon = { Icon(Icons.Default.Inbox, "Available", tint = if (activeTab == "available") PrimaryYellow else TextGray) },
                    label = { Text("Mavjud", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "active",
                    onClick = { activeTab = "active" },
                    icon = { Icon(Icons.Default.DirectionsCar, "Active", tint = if (activeTab == "active") AccentBlue else TextGray) },
                    label = { Text("Faol", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = activeTab == "done",
                    onClick = { activeTab = "done" },
                    icon = { Icon(Icons.Default.CheckCircle, "Done", tint = if (activeTab == "done") AccentGreen else TextGray) },
                    label = { Text("Bajarilgan", fontSize = 10.sp) }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Stats row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CourierStatCard("Mavjud", "${availableOrders.size}", PrimaryYellow, Modifier.weight(1f))
                    CourierStatCard("Faol", "${myOrders.size}", AccentBlue, Modifier.weight(1f))
                    CourierStatCard("Bajarilgan", "${completedOrders.size}", AccentGreen, Modifier.weight(1f))
                }
            }

            when (activeTab) {
                "available" -> {
                    item {
                        Text("Mavjud buyurtmalar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Qabul qilish uchun bosing", color = TextGray, fontSize = 12.sp)
                    }
                    if (availableOrders.isEmpty()) {
                        item { EmptyState("Hozircha yangi buyurtma yo'q", Icons.Default.Inbox) }
                    }
                    items(availableOrders) { order ->
                        CourierOrderCard(order, showAcceptButton = true) {
                            viewModel.updateOrderState(order.id, "Etkazilmoqda")
                        }
                    }
                }
                "active" -> {
                    item {
                        Text("Faol yetkazishlar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    if (myOrders.isEmpty()) {
                        item { EmptyState("Faol yetkazish yo'q", Icons.Default.DirectionsCar) }
                    }
                    items(myOrders) { order ->
                        CourierOrderCard(order, showDeliverButton = true) {
                            viewModel.updateOrderState(order.id, "Etib bordi")
                        }
                    }
                }
                "done" -> {
                    item {
                        Text("Bajarilgan yetkazishlar", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    if (completedOrders.isEmpty()) {
                        item { EmptyState("Hali yetkazilgan buyurtma yo'q", Icons.Default.CheckCircle) }
                    }
                    items(completedOrders) { order ->
                        CourierOrderCard(order)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun CourierTopBar(viewModel: DeliveryViewModel, onLogout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(AccentBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DeliveryDining, "Courier", tint = TextWhite, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Yetkazuvchi Panel", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Hamyon: ${viewModel.courierEarnings.toInt()} UZS", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        IconButton(onClick = onLogout) {
            Icon(Icons.Default.Logout, "Logout", tint = AccentRed)
        }
    }
}

@Composable
fun CourierStatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = DarkCardBg), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = TextGray, fontSize = 11.sp)
        }
    }
}

@Composable
fun CourierOrderCard(
    order: OrderEntity,
    showAcceptButton: Boolean = false,
    showDeliverButton: Boolean = false,
    onAction: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("#${order.id} • ${order.parcelType}", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("${order.cost.toInt()} UZS", color = PrimaryYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, "From", tint = PrimaryYellow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(order.senderAddress, color = TextGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Flag, "To", tint = AccentGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(order.receiverAddress, color = TextGray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${order.distanceKm} km • ${order.transportType}", color = TextGray, fontSize = 11.sp)
                Text("~${order.etaMinutes} min", color = AccentBlue, fontSize = 11.sp)
            }

            if (showAcceptButton) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, "Accept", tint = TextWhite, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Qabul qilish", color = TextWhite, fontWeight = FontWeight.Medium)
                }
            }
            if (showDeliverButton) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Done, "Deliver", tint = TextWhite, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Yetkazildi", color = TextWhite, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun EmptyState(message: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, message, tint = TextGray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(message, color = TextGray, fontSize = 14.sp)
        }
    }
}
