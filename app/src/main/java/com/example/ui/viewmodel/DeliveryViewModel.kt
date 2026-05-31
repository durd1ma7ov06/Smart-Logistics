package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.models.*
import com.example.data.repository.DeliveryRepository
import com.example.data.api.GeminiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class DeliveryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeliveryRepository
    
    // UI state flows bound directly to database
    val usersList: StateFlow<List<UserEntity>>
    val ordersList: StateFlow<List<OrderEntity>>
    val couriersList: StateFlow<List<CourierEntity>>
    val dronesList: StateFlow<List<DroneEntity>>
    val notificationsList: StateFlow<List<NotificationEntity>>
    val paymentsList: StateFlow<List<PaymentEntity>>

    // App State Settings
    var currentLanguage by mutableStateOf("UZ") // "UZ", "RU", "EN"
    var isDarkMode by mutableStateOf(true)

    // Auth State
    var isLoggedIn by mutableStateOf(false)
    var currentUserRole by mutableStateOf("") // "admin", "user", "courier", "driver", "dronist", "moto"
    var currentUserName by mutableStateOf("")
    var currentUserPhone by mutableStateOf("")

    // Registered users (in-memory for simplicity)
    private val registeredUsers = mutableListOf(
        Triple(AdminCredentials.PHONE, AdminCredentials.PASSWORD, "admin")
    )

    // AI Chat States
    var aiChatHistory = mutableStateOf<List<Pair<String, Boolean>>>(emptyList()) // Pair<Message, isUser>
    var isAiLoading by mutableStateOf(false)

    // Active order dynamic tracking state (Simulated)
    var activeTrackingOrder = mutableStateOf<OrderEntity?>(null)
    var simTrackingProgress by mutableStateOf(0.0f) // 0.0 to 1.0
    var simLatLng = mutableStateOf(Pair(41.5533, 60.6317))
    var simDroneBattery by mutableStateOf(100)
    var simLogList = mutableStateOf<List<String>>(emptyList())

    // Simulated Weather Node (API values)
    var weatherTemp by mutableStateOf(26) // Celsius
    var weatherWindSpeed by mutableStateOf(4.5) // m/s
    var weatherRainDensity by mutableStateOf(0) // 0 (none) - 100 (heavy)
    var weatherSnowDensity by mutableStateOf(0) // 0 - 100
    var weatherIsFoggy by mutableStateOf(false)

    // Simulated GPS Map Geo-fences - Urganch city
    val warehousesList = listOf(
        Pair("Urganch Markaziy Pochta", Pair(41.5533, 60.6317)),
        Pair("Urganch Shimoliy Filial", Pair(41.5621, 60.6243)),
        Pair("Urganch Janubiy Filial", Pair(41.5445, 60.6389)),
        Pair("Al-Xorazmiy nomidagi filial", Pair(41.5567, 60.6412))
    )

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DeliveryRepository(database.deliveryDao())

        usersList = repository.allUsers.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        ordersList = repository.allOrders.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        couriersList = repository.allCouriers.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        dronesList = repository.allDrones.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        notificationsList = repository.allNotifications.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
        paymentsList = repository.allPayments.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

        // Check/Seed DB, then setup live simulation ticking
        viewModelScope.launch(Dispatchers.IO) {
            repository.checkAndPrepopulate()
            startSimulationTicking()
        }
    }

    // --- Database Modification Triggers ---

    fun createNewOrder(
        sender: String,
        receiver: String,
        type: String,
        weight: Double,
        volume: String,
        priority: String,
        insurance: Boolean,
        transport: String,
        distanceKm: Double,
        basePrice: Double,
        paymentProvider: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            // Adjust calculation based on weather & traffic
            val finalPrice = calculateFinalPrice(basePrice, transport)
            val etaMinutes = calculateEta(distanceKm, transport)
            val co2Saved = calculateCo2Saved(distanceKm, transport)

            val qr = "SMART_DELIVERY_PAYLOAD_${UUID.randomUUID().toString().hashCode().coerceAtLeast(0)}"

            val newOrder = OrderEntity(
                senderAddress = sender,
                receiverAddress = receiver,
                parcelType = type,
                weight = weight,
                volume = volume,
                priority = priority,
                insuranceEnabled = insurance,
                transportType = transport,
                distanceKm = distanceKm,
                cost = finalPrice,
                status = "Kutilmoqda",
                weatherCondition = getCurrentWeatherName(),
                trafficFactor = getTrafficCoefficient(),
                etaMinutes = etaMinutes,
                qrCodePayload = qr,
                co2SavingsKg = co2Saved
            )

            val orderId = repository.insertOrder(newOrder)

            // Register instant payment
            repository.insertPayment(
                PaymentEntity(
                    orderId = orderId,
                    provider = paymentProvider,
                    amount = finalPrice,
                    status = "To'landi"
                )
            )

            // Subtract from user balance if user exists
            val mainUser = repository.getPrimaryUser()
            if (mainUser != null) {
                val updatedBalance = (mainUser.balance - finalPrice).coerceAtLeast(0.0)
                repository.updateUserBalance(mainUser.id, updatedBalance)
            }

            // Push notifications log
            repository.insertNotification(
                NotificationEntity(
                    title = "Yangi Buyurtma #$orderId",
                    message = "Buyurtmangiz muvaffaqiyatli ro'yxatdan o'tdi. Yetkazish turi: $transport.",
                    type = "Order"
                )
            )

            // Set as active tracking automatically for visualization
            val savedOrder = repository.getOrderById(orderId)
            if (savedOrder != null) {
                startActiveOrderTrackingSimulation(savedOrder)
            }
        }
    }

    fun updateOrderState(orderId: Long, newStatus: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateOrderStatus(orderId, newStatus)
            
            val order = repository.getOrderById(orderId)
            val textMsg = when(newStatus) {
                "Qabul qilindi" -> "Buyurtma #$orderId qabul qilindi. Drone/Kuryer tayyorlanmoqda."
                "Etkazilmoqda" -> "Buyurtma #$orderId kuryerga berildi va yo'lga chiqdi."
                "Etib bordi" -> {
                    // Pul kuryer hamyoniga tushadi
                    courierEarnings += order?.cost ?: 0.0
                    "Buyurtma #$orderId muvaffaqiyatli yetkazib berildi! Rahmat."
                }
                "Bekor qilindi" -> "Buyurtma #$orderId rad etildi yoki bekor qilindi."
                else -> "Buyurtma #$orderId holati yangilandi: $newStatus"
            }
            
            repository.insertNotification(
                NotificationEntity(
                    title = "Buyurtma Status Yangilanishi",
                    message = textMsg,
                    type = "Order"
                )
            )
            
            // Sync with tracking simulation if selected
            if (activeTrackingOrder.value?.id == orderId) {
                activeTrackingOrder.value = order
                if (newStatus == "Etkazilmoqda") {
                    simTrackingProgress = 0.0f
                }
            }
        }
    }

    fun addCustomDrone(name: String, model: String, maxWeight: Double, range: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val drone = DroneEntity(
                name = name,
                droneType = model,
                batteryPercent = 100,
                rangeKm = range,
                maxWeightKg = maxWeight,
                status = "Garbajda",
                statusDesc = "Yangi qo'shildi. Ishga tayyor."
            )
            repository.insertDrone(drone)
            repository.insertNotification(
                NotificationEntity(
                    title = "Yangi Dron Qo'shildi",
                    message = "$name ($model) dronlar tizimiga muvaffaqiyatli birlashtirildi.",
                    type = "Drone"
                )
            )
        }
    }

    fun sendSystemNotification(title: String, body: String, labelType: String = "System") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertNotification(
                NotificationEntity(title = title, message = body, type = labelType)
            )
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.markAllNotificationsAsRead()
        }
    }

    // --- Authentication ---

    // Urganch real addresses for autocomplete
    val urgenchAddresses = listOf(
        "Urganch sh., Al-Xorazmiy ko'chasi, 1-uy",
        "Urganch sh., Yangi hayot MFY, 15-uy",
        "Urganch sh., Mustaqillik ko'chasi, 42",
        "Urganch sh., Pahlavon Mahmud ko'chasi, 8",
        "Urganch sh., Amir Temur ko'chasi, 23",
        "Urganch sh., Navoiy ko'chasi, 56",
        "Urganch sh., Bog'ishamol MFY, 3-uy",
        "Urganch sh., O'zbekiston ko'chasi, 77",
        "Urganch sh., Xonqa yo'li, 12-uy",
        "Urganch sh., Tinchlik MFY, 9-uy",
        "Urganch sh., Beruniy ko'chasi, 31",
        "Urganch sh., Markaziy bozor yoni, 5",
        "Urganch sh., Farg'ona ko'chasi, 19-uy",
        "Urganch sh., Do'stlik ko'chasi, 44",
        "Urganch sh., Yangi bozor, 2-qator"
    )

    // Courier earnings wallet
    var courierEarnings by mutableStateOf(0.0)

    fun authenticateUser(phone: String, password: String): String? {
        // Check admin first
        if (phone == AdminCredentials.PHONE && password == AdminCredentials.PASSWORD) {
            isLoggedIn = true
            currentUserRole = "admin"
            currentUserName = AdminCredentials.NAME
            currentUserPhone = phone
            return "admin"
        }
        // Check registered users
        val user = registeredUsers.find { it.first == phone && it.second == password }
        if (user != null) {
            isLoggedIn = true
            currentUserRole = user.third
            currentUserPhone = phone
            return user.third
        }
        return null
    }

    fun registerUser(name: String, phone: String, password: String, role: String): Boolean {
        // Check if already exists
        if (registeredUsers.any { it.first == phone }) return false
        registeredUsers.add(Triple(phone, password, role))
        isLoggedIn = true
        currentUserRole = role
        currentUserName = name
        currentUserPhone = phone
        return true
    }

    fun logout() {
        isLoggedIn = false
        currentUserRole = ""
        currentUserName = ""
        currentUserPhone = ""
    }

    // --- Weather Simulator Knobs ---

    fun updateWeatherData(temp: Int, wind: Double, rain: Int, fog: Boolean) {
        weatherTemp = temp
        weatherWindSpeed = wind
        weatherRainDensity = rain
        weatherIsFoggy = fog
    }

    fun getDroneWarningDetails(): String? {
        return when {
            weatherWindSpeed > 12.0 -> {
                if (currentLanguage == "RU") "Внимание: Ветер превышает лимит (12 м/с). Дроны посажены!"
                else if (currentLanguage == "EN") "Caution: Wind speed exceeds drone limit (12 m/s). Flights grounded!"
                else "Diqqat: Kuchli shamol (12 m/s dan baland). Dron parvozlari to'xtatildi!"
            }
            weatherRainDensity > 60 -> {
                if (currentLanguage == "RU") "Внимание: Ливень снижает электробезопасность. Дроны заблокированы!"
                else if (currentLanguage == "EN") "Caution: Heavy torrential rain blocks UAV operation."
                else "Diqqat: Shiddatli jala! Dron tizimi xavfsizlik uchun bloklandi!"
            }
            else -> null
        }
    }

    // --- AI Chatbot Interface (Direct REST integration with simulation backup) ---

    fun postChatMessage(userPrompt: String) {
        if (userPrompt.trim().isEmpty()) return
        
        // Append user chat input
        aiChatHistory.value = aiChatHistory.value + Pair(userPrompt, true)
        isAiLoading = true

        viewModelScope.launch {
            val response = GeminiClient.generateResponse(userPrompt, currentLanguage)
            aiChatHistory.value = aiChatHistory.value + Pair(response, false)
            isAiLoading = false
        }
    }

    // --- Calculations helpers ---

    fun calculateFinalPrice(base: Double, transport: String): Double {
        var multiplier = 1.0
        // Ob-havo ta'sirida narx o'zgarishi
        if (weatherRainDensity > 0) multiplier += 0.15
        if (weatherWindSpeed > 10.0) multiplier += 0.10
        if (weatherIsFoggy) multiplier += 0.05
        
        // Priority
        val transportCoeff = when (transport) {
            "Mini Dron", "Standart Dron" -> 1.3
            "Premium Dron", "Sanoat Droni" -> 1.6
            "Cargo Truck" -> 1.5
            "Electric Vehicle" -> 0.95 // Eco savings discount
            else -> 1.1
        }
        
        return base * transportCoeff * multiplier
    }

    fun calculateEta(distance: Double, transport: String): Int {
        val speedKmh = when(transport) {
            "Kuryer" -> 20.0
            "Mototsikl" -> 40.0
            "Yengil avto", "Elektr transport" -> 45.0
            "Yuk avto", "Cargo Truck" -> 35.0
            "Mini Dron", "Standart Dron" -> 60.0
            "Premium Dron", "Sanoat Droni" -> 80.0
            else -> 30.0
        }
        
        var minutes = ((distance / speedKmh) * 60).toInt()
        
        // Traffic penalty
        minutes = (minutes * getTrafficCoefficient()).toInt()
        
        // Weather impact
        if (weatherRainDensity > 40) minutes += 10
        if (weatherIsFoggy) minutes += 15
        
        return minutes.coerceAtLeast(4)
    }

    fun calculateCo2Saved(distance: Double, transport: String): Double {
        // Average diesel courier generates 0.18 kg CO2 per km.
        // Electric cars and Drones save almost all fuel emissions!
        return when(transport) {
            "Elektr transport", "Mini Dron", "Standart Dron", "Premium Dron", "Sanoat Droni" -> {
                distance * 0.18
            }
            "Mototsikl" -> {
                distance * 0.09
            }
            else -> 0.0
        }
    }

    private fun getTrafficCoefficient(): Double {
        // Traffic based on local simulated hours
        return 1.25 // Normal mild congestion
    }

    private fun getCurrentWeatherName(): String {
        return when {
            weatherRainDensity > 50 -> "Yomg'ir"
            weatherWindSpeed > 8.0 -> "Shamol"
            weatherIsFoggy -> "Tuman"
            weatherSnowDensity > 0 -> "Qor"
            else -> "Ochiq"
        }
    }

    // --- Simulated Real-time Tracking Loop (A Ticking Handler) ---

    private fun startActiveOrderTrackingSimulation(order: OrderEntity) {
        activeTrackingOrder.value = order
        simTrackingProgress = 0.0f
        simDroneBattery = 100
        simLogList.value = listOf(
            "[19:25] Hub: Paket tartiblandi.",
            "[19:25] Hub: Marshrut optizimatsiya qilindi."
        )
    }

    private suspend fun startSimulationTicking() {
        while (true) {
            delay(4000) // Ticks every 4 seconds
            
            // Find any "InProgress" order or simulate one from active tracking
            val order = activeTrackingOrder.value
            if (order != null) {
                if (order.status == "Kutilmoqda") {
                    // Automatically promote to "Etkazilmoqda" for visual feedback
                    repository.updateOrderStatus(order.id, "Etkazilmoqda")
                    activeTrackingOrder.value = order.copy(status = "Etkazilmoqda")
                    addSimLog("[Sim-System] Buyurtma #${order.id} qabul qilindi. Transport parvozga/yo'lga chiqdi.")
                } else if (order.status == "Etkazilmoqda") {
                    // Tick progress bar
                    val nextProgress = simTrackingProgress + 0.15f
                    if (nextProgress >= 1.0f) {
                        simTrackingProgress = 1.0f
                        repository.updateOrderStatus(order.id, "Etib bordi")
                        activeTrackingOrder.value = order.copy(status = "Etib bordi", etaMinutes = 0)
                        addSimLog("[Muvaffaqiyat] Hub: Buyurtma #${order.id} manzilga yetib bordi! Paket QR-kod skanerdan o'tdi.")
                        
                        repository.insertNotification(
                            NotificationEntity(
                                title = "Muvaffaqiyatli Yetkazildi 🎉",
                                message = "Buyurtma #${order.id} ko'rsatilgan manzilga yetkazildi.",
                                type = "Order"
                            )
                        )
                    } else {
                        simTrackingProgress = nextProgress
                        // Drones drain battery, ground vehicles report GPS points
                        if (order.transportType.contains("Dron")) {
                            simDroneBattery = (100 - (nextProgress * 40).toInt()).coerceAtLeast(10)
                        }
                        
                        // Shift GPS coordinate within Urgench
                        val startLat = 41.5621
                        val startLng = 60.6243
                        val endLat = 41.5445
                        val endLng = 60.6389
                        
                        val curLat = startLat + (endLat - startLat) * simTrackingProgress
                        val curLng = startLng + (endLng - startLng) * simTrackingProgress
                        simLatLng.value = Pair(curLat, curLng)

                        // Push some interesting logs dynamically
                        val eventLogs = listOf(
                            "Yo'nalish balandligi barqaror. Telemertiya normal.",
                            "GPS signali a'lo. Tezlik: 54 km/soat.",
                            "Shamol qarshiligi: ${weatherWindSpeed} m/s. AI dvigatel quvvatini avto-mosladi.",
                            "Toshkent markaziy zonasisidan o'tilmoqda.",
                            "Yakuniy manzilga qolgan masofa: ${( (1.0 - simTrackingProgress) * order.distanceKm ).toString().take(4)} km."
                        )
                        addSimLog("[GPS Telemetriya] " + eventLogs[(simTrackingProgress * 10).toInt() % eventLogs.size])
                    }
                }
            }
        }
    }

    private fun addSimLog(entry: String) {
        val currentLogs = simLogList.value.toMutableList()
        if (currentLogs.size > 8) {
            currentLogs.removeAt(0)
        }
        currentLogs.add(entry)
        simLogList.value = currentLogs
    }

    fun selectActiveOrderForTracking(order: OrderEntity) {
        activeTrackingOrder.value = order
        simTrackingProgress = if (order.status == "Etib bordi") 1.0f else 0.4f
        simLatLng.value = Pair(41.5533, 60.6317)
        simDroneBattery = 65
        simLogList.value = listOf(
            "[19:25] Qo'lda biriktirildi: #" + order.id,
            "[19:25] GPS tizimi ulandi."
        )
    }
}
