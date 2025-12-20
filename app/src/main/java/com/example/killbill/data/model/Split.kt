package com.example.killbill.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a canonical, user-defined item.
 * e.g., "Milk", "Potatoes"
 */
@Entity(tableName = "saved_item")
data class SavedItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val canonicalName: String
)

/**
 * Maps a cleaned, normalized, space-less version of an OCR'd item description
 * to a canonical SavedItem. This allows for many OCR variations ("potat", "potatoeskg")
 * to map to the same item.
 */
@Entity(tableName = "item_synonym", primaryKeys = ["synonym"])
data class ItemSynonym(
    val synonym: String,
    val savedItemId: Long
)

/**
 * Stores the default split for a canonical SavedItem.
 */
@Entity(tableName = "item_split", primaryKeys = ["savedItemId"])
data class ItemSplit(
    val savedItemId: Long,
    val userIds: String // Comma-separated list of user IDs, e.g., "1,3,4"
)
