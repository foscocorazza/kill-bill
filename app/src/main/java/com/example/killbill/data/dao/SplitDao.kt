package com.example.killbill.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.killbill.data.model.ItemSplit
import com.example.killbill.data.model.ItemSynonym
import com.example.killbill.data.model.SavedItem

@Dao
interface SplitDao {

    // SavedItem queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedItem(item: SavedItem): Long

    @Query("SELECT * FROM saved_item WHERE canonicalName = :name")
    suspend fun getSavedItemByName(name: String): SavedItem?

    @Query("SELECT * FROM saved_item")
    suspend fun getAllSavedItems(): List<SavedItem>
    
    @Query("DELETE FROM saved_item WHERE id = :id")
    suspend fun deleteSavedItem(id: Long)

    // ItemSynonym queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSynonym(synonym: ItemSynonym)

    @Query("SELECT * FROM item_synonym WHERE synonym = :synonym")
    suspend fun getSynonym(synonym: String): ItemSynonym?
    
    @Query("SELECT * FROM item_synonym WHERE savedItemId = :savedItemId")
    suspend fun getSynonymsForItem(savedItemId: Long): List<ItemSynonym>
    
    @Query("UPDATE item_synonym SET savedItemId = :newSavedItemId WHERE savedItemId = :oldSavedItemId")
    suspend fun updateSynonymsSavedItemId(oldSavedItemId: Long, newSavedItemId: Long)

    // ItemSplit queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSplit(split: ItemSplit)

    @Query("SELECT * FROM item_split WHERE savedItemId = :savedItemId")
    suspend fun getSplit(savedItemId: Long): ItemSplit?
    
    @Transaction
    suspend fun mergeItems(fromItemId: Long, toItemId: Long) {
        updateSynonymsSavedItemId(fromItemId, toItemId)
        deleteSavedItem(fromItemId)
    }

    @Query("DELETE FROM item_synonym")
    suspend fun clearSynonyms()

    @Query("DELETE FROM item_split")
    suspend fun clearSplits()

    @Query("DELETE FROM saved_item")
    suspend fun clearSavedItems()

    @Transaction
    suspend fun nukeAll() {
        clearSynonyms()
        clearSplits()
        clearSavedItems()
    }
}
