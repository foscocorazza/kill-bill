package com.example.killbill.ui.history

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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SessionDetails(
    val session: Session,
    val payer: User,
    val totals: Map<String, Double>
)

class SessionHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionDao = AppDatabase.getDatabase(application).sessionDao()
    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val receiptDao = AppDatabase.getDatabase(application).receiptDao()
    private val receiptEntryDao = AppDatabase.getDatabase(application).receiptEntryDao()

    private val _sessions = MutableStateFlow<List<SessionDetails>>(emptyList())
    val sessions: StateFlow<List<SessionDetails>> = _sessions.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
            loadAllSessions()
        }
    }

    private suspend fun loadAllSessions() {
        val allSessions = sessionDao.getAllSessions()
        val sessionDetailsList = mutableListOf<SessionDetails>()

        for (session in allSessions) {
            val payer = _users.value.find { it.id == session.payerId }
            if (payer != null) {
                val userTotals = mutableMapOf<String, Double>()
                _users.value.forEach { user ->
                    userTotals[user.name] = 0.0
                }

                val receipts = receiptDao.getReceiptsForSession(session.id)
                for (receipt in receipts) {
                    val entries = receiptEntryDao.getEntriesForReceipt(receipt.id)
                    for (entry in entries) {
                        val userIds = entry.userIds.split(",").filter { it.isNotEmpty() }.map { it.toInt() }
                        val numberOfPeople = userIds.size
                        val amountPerPerson = if (numberOfPeople > 0) entry.amount / numberOfPeople else 0.0

                        userIds.forEach { userId ->
                            val user = _users.value.find { it.id == userId }
                            if (user != null) {
                                userTotals[user.name] = (userTotals[user.name] ?: 0.0) + amountPerPerson
                            }
                        }
                    }
                }
                sessionDetailsList.add(SessionDetails(session, payer, userTotals))
            }
        }
        _sessions.value = sessionDetailsList
    }

    fun reopenSession(sessionId: Long) {
        viewModelScope.launch {
            val session = sessionDao.getSessionById(sessionId)
            if (session != null && session.status == "concluded") {
                sessionDao.update(session.copy(status = "ongoing"))
                loadAllSessions()
            }
        }
    }

    fun deleteSession(session: Session) {
        viewModelScope.launch {
            sessionDao.delete(session)
            loadAllSessions()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                return SessionHistoryViewModel(application) as T
            }
        }
    }
}