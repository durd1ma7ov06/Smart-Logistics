package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "Sender", "Courier", "Admin"
    val balance: Double = 500000.0, // Default balance in sum (UZS)
    val avatarUrl: String = ""
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderAddress: String,
    val receiverAddress: String,
    val parcelType: String, // "Hujjat", "Posilka", "Tibbiy", "Tez buziladigan", "Katta yuk"
    val weight: Double, // in kg
    val volume: String, // e.g. "30x20x15 sm"
    val priority: String, // "Oddiy", "Tezkor", "Favqulodda"
    val insuranceEnabled: Boolean,
    val transportType: String, // "Kuryer", "Mototsikl", "Yengil avto", "Yuk avto", "Elektr transport", "Mini Dron", "Standart Dron", "Premium Dron", "Sanoat Droni"
    val distanceKm: Double,
    val cost: Double, // in UZS
    val status: String, // "Kutilmoqda", "Qabul qilindi", "Etkazilmoqda", "Etib bordi", "Bekor qilindi"
    val weatherCondition: String, // "Ochiq", "Yomg'ir", "Qor", "Shamol", "Tuman"
    val trafficFactor: Double, // e.g. 1.0 (low), 1.5 (high)
    val etaMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val qrCodePayload: String = "",
    val isFaceVerified: Boolean = false,
    val digitalSignature: String = "",
    val co2SavingsKg: Double = 0.0 // CO2 saved compared to diesel truck
)

@Entity(tableName = "couriers")
data class CourierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val vehicleType: String,
    val rating: Double,
    val status: String, // "Faol", "Band", "Oflayn"
    val deliveryCount: Int = 0,
    val latitude: Double = 41.311081, // Default Toshkent coordinates
    val longitude: Double = 69.240562
)

@Entity(tableName = "drones")
data class DroneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val droneType: String, // "Mini Drone", "Standard Drone", "Premium Drone", "Industrial Drone"
    val batteryPercent: Int = 100,
    val rangeKm: Double,
    val maxWeightKg: Double,
    val status: String, // "Garbajda", "Uchmoqda", "Zaryadlanmoqda", "Muntazam xizmatda"
    val maintenanceHistory: String = "Xizmat ko'rsatilmadi",
    val statusDesc: String = "Sog'lom",
    val latitude: Double = 41.311081,
    val longitude: Double = 69.240562
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val type: String, // "Order", "Drone", "System", "Payment"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val provider: String, // "Click", "Payme", "Uzum Bank", "Visa", "Mastercard"
    val amount: Double,
    val status: String, // "To'landi", "Xato", "Kutilmoqda"
    val timestamp: Long = System.currentTimeMillis()
)
