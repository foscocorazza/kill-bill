package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val payerId: Int,
    val creationDate: Date,
    val status: String // "ongoing" or "concluded"
)
