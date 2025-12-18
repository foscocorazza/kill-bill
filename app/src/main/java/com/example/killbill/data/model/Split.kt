package com.example.killbill.data.model

import androidx.room.Entity

@Entity(tableName = "splits", primaryKeys = ["receiptEntryId", "userId"])
data class Split(
    val receiptEntryId: Long,
    val userId: Int
)