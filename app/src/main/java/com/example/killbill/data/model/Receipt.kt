package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "receipts")
data class Receipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val payerId: Int,
    val date: Date,
    val total: Double,
    val type: String // Lidl, Fotex, Other
)