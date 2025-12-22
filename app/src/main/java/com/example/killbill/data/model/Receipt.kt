package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "receipts",
    foreignKeys = [
        ForeignKey(
            entity = Session::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class Receipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val total: Double,
    val type: String, // Lidl, Fotex, Other
    val date: Date
)
