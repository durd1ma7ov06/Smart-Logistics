package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auth_users")
data class AuthUser(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phone: String,
    val password: String,
    val fullName: String,
    val role: String, // "admin", "user", "courier", "driver", "dronist", "moto"
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// Predefined admin credentials
object AdminCredentials {
    const val PHONE = "+998901234567"
    const val PASSWORD = "admin2024"
    const val NAME = "Admin Boshqaruvchi"
}
