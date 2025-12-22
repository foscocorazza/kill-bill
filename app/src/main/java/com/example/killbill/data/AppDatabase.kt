package com.example.killbill.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.killbill.data.dao.ReceiptDao
import com.example.killbill.data.dao.ReceiptEntryDao
import com.example.killbill.data.dao.SessionDao
import com.example.killbill.data.dao.SplitDao
import com.example.killbill.data.dao.UserDao
import com.example.killbill.data.model.DateConverter
import com.example.killbill.data.model.ItemSplit
import com.example.killbill.data.model.ItemSynonym
import com.example.killbill.data.model.Receipt
import com.example.killbill.data.model.ReceiptEntry
import com.example.killbill.data.model.SavedItem
import com.example.killbill.data.model.Session
import com.example.killbill.data.model.User

@Database(entities = [User::class, Receipt::class, ReceiptEntry::class, SavedItem::class, ItemSynonym::class, ItemSplit::class, Session::class], version = 3)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun receiptDao(): ReceiptDao
    abstract fun receiptEntryDao(): ReceiptEntryDao
    abstract fun splitDao(): SplitDao
    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kill_bill_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
