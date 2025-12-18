package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "receipt_entries")
data class ReceiptEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptId: Long,
    val description: String,
    val amount: Double
)