package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.killbill.data.model.Receipt

@Dao
interface ReceiptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(receipt: Receipt): Long

    @Query("SELECT * FROM receipts WHERE sessionId = :sessionId")
    suspend fun getReceiptsForSession(sessionId: Long): List<Receipt>
}