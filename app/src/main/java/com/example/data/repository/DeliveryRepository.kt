package com.example.data.repository

import com.example.data.dao.DeliveryDao
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class DeliveryRepository(private val deliveryDao: DeliveryDao) {

    val allUsers: Flow<List<UserEntity>> = deliveryDao.getAllUsers()
    val allOrders: Flow<List<OrderEntity>> = deliveryDao.getAllOrders()
    val allCouriers: Flow<List<CourierEntity>> = deliveryDao.getAllCouriers()
    val allDrones: Flow<List<DroneEntity>> = deliveryDao.getAllDrones()
    val allNotifications: Flow<List<NotificationEntity>> = deliveryDao.getAllNotifications()
    val allPayments: Flow<List<PaymentEntity>> = deliveryDao.getAllPayments()

    suspend fun getPrimaryUser(): UserEntity? = deliveryDao.getPrimaryUser()

    suspend fun insertUser(user: UserEntity): Long = deliveryDao.insertUser(user)

    suspend fun updateUserBalance(userId: Long, newBalance: Double) = deliveryDao.updateUserBalance(userId, newBalance)

    suspend fun getOrderById(orderId: Long): OrderEntity? = deliveryDao.getOrderById(orderId)

    suspend fun insertOrder(order: OrderEntity): Long = deliveryDao.insertOrder(order)

    suspend fun updateOrderStatus(orderId: Long, status: String) = deliveryDao.updateOrderStatus(orderId, status)

    suspend fun deleteOrderById(orderId: Long) = deliveryDao.deleteOrderById(orderId)

    suspend fun insertCourier(courier: CourierEntity): Long = deliveryDao.insertCourier(courier)

    suspend fun updateCourierState(courierId: Long, status: String, rating: Double) =
        deliveryDao.updateCourierState(courierId, status, rating)

    suspend fun insertDrone(drone: DroneEntity): Long = deliveryDao.insertDrone(drone)

    suspend fun getDroneById(droneId: Long): DroneEntity? = deliveryDao.getDroneById(droneId)

    suspend fun updateDroneStatus(droneId: Long, battery: Int, status: String) =
        deliveryDao.updateDroneStatus(droneId, battery, status)

    suspend fun insertNotification(notification: NotificationEntity): Long =
        deliveryDao.insertNotification(notification)

    suspend fun markAllNotificationsAsRead() = deliveryDao.markAllNotificationsAsRead()

    suspend fun insertPayment(payment: PaymentEntity): Long = deliveryDao.insertPayment(payment)

    // Prepopulate starting data - Real Urgench city addresses
    suspend fun checkAndPrepopulate() {
        // No fake users - users register themselves
        val existingUser = deliveryDao.getPrimaryUser()
        if (existingUser == null) {
            // System admin account only
            deliveryDao.insertUser(
                UserEntity(
                    id = 1,
                    name = "Admin",
                    email = "admin@smartpochta.uz",
                    phone = "+998901234567",
                    role = "Admin",
                    balance = 0.0,
                    avatarUrl = ""
                )
            )
        }

        // Prepopulate Couriers - empty, they register themselves
        val existingCouriers = deliveryDao.getAllCouriers().firstOrNull()
        if (existingCouriers.isNullOrEmpty()) {
            // No fake couriers - real couriers will register
        }

        // Prepopulate Drones - company owned fleet
        val existingDrones = deliveryDao.getAllDrones().firstOrNull()
        if (existingDrones.isNullOrEmpty()) {
            val list = listOf(
                DroneEntity(1, "Urganch Dron-01", "Mini Drone", 100, 5.0, 2.0, "Garbajda", "Tayyor"),
                DroneEntity(2, "Urganch Dron-02", "Standard Drone", 100, 15.0, 5.0, "Garbajda", "Tayyor")
            )
            for (d in list) deliveryDao.insertDrone(d)
        }

        // No fake notifications
        val existingNotifications = deliveryDao.getAllNotifications().firstOrNull()
        if (existingNotifications.isNullOrEmpty()) {
            deliveryDao.insertNotification(
                NotificationEntity(1, "Xush kelibsiz!", "Smart Pochta tizimiga xush kelibsiz! Urganch bo'ylab tez va ishonchli yetkazib berish xizmati.", "System")
            )
        }

        // No fake orders - real orders created by users
    }
}
