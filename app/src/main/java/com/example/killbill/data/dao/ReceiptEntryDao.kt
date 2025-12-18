package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import com.example.killbill.data.model.ReceiptEntry

@Dao
interface ReceiptEntryDao {
    @Insert
    suspend fun insertAll(entries: List<ReceiptEntry>)
}