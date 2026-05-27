package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val firstName: String,
    val lastName: String,
    val authorizedId: String,
    val password: String,
    val role: String, // "ADMIN", "INSTRUCTOR", "PARTICIPANT"
    val isApproved: Boolean = false, // Must be approved by Admin
    val createdAt: Long = System.currentTimeMillis()
)
