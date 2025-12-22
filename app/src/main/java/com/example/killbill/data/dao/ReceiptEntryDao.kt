package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.killbill.data.model.ReceiptEntry

@Dao
interface ReceiptEntryDao {
    @Insert
    suspend fun insertAll(entries: List<ReceiptEntry>)

    @Query("SELECT * FROM receipt_entries WHERE receiptId = :receiptId")
    suspend fun getEntriesForReceipt(receiptId: Long): List<ReceiptEntry>
}