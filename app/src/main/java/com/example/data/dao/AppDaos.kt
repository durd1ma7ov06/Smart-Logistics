package com.example.data.dao

import androidx.room.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DeliveryDao {

    // --- Users ---
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getPrimaryUser(): UserEntity?

    @Query("UPDATE users SET balance = :newBalance WHERE id = :userId")
    suspend fun updateUserBalance(userId: Long, newBalance: Double)

    // --- Orders ---
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrderById(orderId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String)

    @Query("DELETE FROM orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)

    // --- Couriers ---
    @Query("SELECT * FROM couriers")
    fun getAllCouriers(): Flow<List<CourierEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourier(courier: CourierEntity): Long

    @Query("UPDATE couriers SET status = :status, rating = :rating WHERE id = :courierId")
    suspend fun updateCourierState(courierId: Long, status: String, rating: Double)

    // --- Drones ---
    @Query("SELECT * FROM drones")
    fun getAllDrones(): Flow<List<DroneEntity>>

    @Query("SELECT * FROM drones WHERE id = :droneId")
    suspend fun getDroneById(droneId: Long): DroneEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrone(drone: DroneEntity): Long

    @Query("UPDATE drones SET batteryPercent = :battery, status = :status WHERE id = :droneId")
    suspend fun updateDroneStatus(droneId: Long, battery: Int, status: String)

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // --- Payments ---
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long
}
