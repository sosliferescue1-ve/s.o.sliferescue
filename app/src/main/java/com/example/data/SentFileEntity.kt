package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sent_files")
data class SentFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderEmail: String,
    val recipientEmail: String,
    val subject: String,
    val body: String,
    val fileName: String,
    val fileSize: String,
    val fileType: String, // "DOCUMENT", "PHOTO", "VIDEO"
    val timestamp: Long = System.currentTimeMillis()
)
