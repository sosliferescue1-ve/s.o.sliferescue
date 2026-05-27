package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val submitterEmail: String,
    val targetName: String, // Nombre del instructor o participante
    val complaintType: String, // Tipo de queja
    val whenHappened: String, // Cuándo sucedió
    val instructorOnDuty: String, // Qué instructor estaba de turno o presente
    val timestamp: Long = System.currentTimeMillis()
)
