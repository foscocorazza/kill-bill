package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "receipt_entries",
    foreignKeys = [
        ForeignKey(
            entity = Receipt::class,
            parentColumns = ["id"],
            childColumns = ["receiptId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("receiptId")]
)
data class ReceiptEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptId: Long,
    val description: String,
    val amount: Double,
    val userIds: String
)
