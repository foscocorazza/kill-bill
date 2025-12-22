package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.killbill.data.model.Session

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: Session): Long

    @Update
    suspend fun update(session: Session)

    @Query("SELECT * FROM sessions WHERE status = 'ongoing' LIMIT 1")
    suspend fun getOngoingSession(): Session?

    @Query("SELECT * FROM sessions WHERE status = 'concluded' ORDER BY creationDate DESC")
    suspend fun getConcludedSessions(): List<Session>
    
    @Query("SELECT * FROM sessions ORDER BY creationDate DESC")
    suspend fun getAllSessions(): List<Session>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): Session?
}
