package com.example.killbill.ui.newsession

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.Session
import com.example.killbill.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Date

class NewSessionViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val sessionDao = AppDatabase.getDatabase(application).sessionDao()

    private val _payers = MutableStateFlow<List<User>>(emptyList())
    val payers: StateFlow<List<User>> = _payers

    init {
        viewModelScope.launch {
            _payers.value = userDao.getAll()
        }
    }

    suspend fun createSession(payerName: String): Long {
        val payer = _payers.value.find { it.name == payerName }
        if (payer != null) {
            val newSession = Session(
                payerId = payer.id,
                creationDate = Date(),
                status = "ongoing"
            )
            return sessionDao.insert(newSession)
        } else {
            return 0
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                // Get the Application object from extras
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                return NewSessionViewModel(application) as T
            }
        }
    }
}