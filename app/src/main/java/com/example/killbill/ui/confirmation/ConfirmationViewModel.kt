package com.example.killbill.ui.confirmation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.Receipt
import com.example.killbill.data.model.ReceiptEntry
import com.example.killbill.data.model.Session
import com.example.killbill.data.model.User
import com.example.killbill.parsers.ParsedItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.Date

class ConfirmationViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val sessionDao = AppDatabase.getDatabase(application).sessionDao()
    private val receiptDao = AppDatabase.getDatabase(application).receiptDao()
    private val receiptEntryDao = AppDatabase.getDatabase(application).receiptEntryDao()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _currentReceiptSplitTotals = MutableStateFlow<Map<String, Double>>(emptyMap())
    val currentReceiptSplitTotals: StateFlow<Map<String, Double>> = _currentReceiptSplitTotals.asStateFlow()

    private val _sessionSplitTotals = MutableStateFlow<Map<String, Double>>(emptyMap())
    val sessionSplitTotals: StateFlow<Map<String, Double>> = _sessionSplitTotals.asStateFlow()

    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total.asStateFlow()

    private var currentSession: Session? = null

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
            val sessionId = savedStateHandle.get<Long>("sessionId")
            if (sessionId != null) {
                currentSession = sessionDao.getSessionById(sessionId)
                calculateSessionTotals()
            }
            calculateCurrentReceiptTotals()
        }
    }

    private fun calculateCurrentReceiptTotals() {
        val itemsJson = savedStateHandle.get<String>("items") ?: "[]"
        val splitsJson = savedStateHandle.get<String>("splits") ?: "{}"
        val totalAmount = savedStateHandle.get<Float>("total") ?: 0.0f
        _total.value = totalAmount.toString().toDouble()

        val items = Json.decodeFromString<List<ParsedItem>>(itemsJson)
        val splits = Json.decodeFromString<Map<String, Map<Int, Boolean>>>(splitsJson)

        val userTotals = mutableMapOf<String, Double>()
        _users.value.forEach { user ->
            userTotals[user.name] = 0.0
        }

        items.forEach { item ->
            val itemSplits = splits[item.description]
            val numberOfPeople = itemSplits?.count { it.value } ?: 1
            val amountPerPerson = if (numberOfPeople > 0) (item.discountedAmount) / numberOfPeople else 0.0

            itemSplits?.forEach { (userId, isSelected) ->
                if (isSelected) {
                    val user = _users.value.find { it.id == userId }
                    if (user != null) {
                        userTotals[user.name] = (userTotals[user.name] ?: 0.0) + amountPerPerson
                    }
                }
            }
        }
        _currentReceiptSplitTotals.value = userTotals
    }

    private suspend fun calculateSessionTotals() {
        val userTotals = mutableMapOf<String, Double>()
        _users.value.forEach { user ->
            userTotals[user.name] = 0.0
        }

        currentSession?.let { session ->
            val receipts = receiptDao.getReceiptsForSession(session.id)
            receipts.forEach { receipt ->
                val entries = receiptEntryDao.getEntriesForReceipt(receipt.id)
                entries.forEach { entry ->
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
        }
        _sessionSplitTotals.value = userTotals
    }

    fun saveReceiptAndContinue(onComplete: () -> Unit) {
        viewModelScope.launch {
            saveCurrentReceipt()
            calculateSessionTotals()
            onComplete()
        }
    }

    fun finishSession(onComplete: () -> Unit) {
        viewModelScope.launch {
            saveCurrentReceipt()
            currentSession?.let {
                sessionDao.update(it.copy(status = "concluded"))
            }
            onComplete()
        }
    }

    private suspend fun saveCurrentReceipt() {
        val itemsJson = savedStateHandle.get<String>("items") ?: "[]"
        val splitsJson = savedStateHandle.get<String>("splits") ?: "{}"
        val totalAmount = savedStateHandle.get<Float>("total") ?: 0.0f
        val receiptType = savedStateHandle.get<String>("type") ?: "Other"

        val items = Json.decodeFromString<List<ParsedItem>>(itemsJson)
        val splits = Json.decodeFromString<Map<String, Map<Int, Boolean>>>(splitsJson)

        currentSession?.let { session ->
            val receiptId = receiptDao.insert(
                Receipt(
                    sessionId = session.id,
                    total = totalAmount.toDouble(),
                    type = receiptType,
                    date = Date()
                )
            )

            val receiptEntries = items.map { item ->
                val itemSplits = splits[item.description]
                val userIds = itemSplits?.filter { it.value }?.keys?.joinToString(",") { it.toString() } ?: ""
                ReceiptEntry(
                    receiptId = receiptId,
                    description = item.description,
                    amount = item.amount,
                    userIds = userIds
                )
            }
            receiptEntryDao.insertAll(receiptEntries)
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
                val savedStateHandle = extras.createSavedStateHandle()
                return ConfirmationViewModel(application, savedStateHandle) as T
            }
        }
    }
}
