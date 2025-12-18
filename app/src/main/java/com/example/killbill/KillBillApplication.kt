package com.example.killbill

import android.app.Application
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class KillBillApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Pre-populate the database with users
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getDatabase(this@KillBillApplication)
            val users = listOf(
                User(1, "Audrius"),
                User(2, "Simone"),
                User(3, "Kristina")
            )
            database.userDao().insertAll(users)
        }
    }
}