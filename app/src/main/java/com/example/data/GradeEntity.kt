package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val participantEmail: String,
    val instructorEmail: String,
    val subject: String,
    val score: Double,
    val maxScore: Double = 100.0,
    val comments: String,
    val timestamp: Long = System.currentTimeMillis()
)
