package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.killbill.data.model.Split

@Dao
interface SplitDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(splits: List<Split>)
}