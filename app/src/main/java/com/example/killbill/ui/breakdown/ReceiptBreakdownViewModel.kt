package com.example.killbill.ui.breakdown

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.User
import com.example.killbill.parsers.LidlReceiptParser
import com.example.killbill.parsers.ParsedReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReceiptBreakdownViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()

    private val _receipt = MutableStateFlow<ParsedReceipt?>(null)
    val receipt: StateFlow<ParsedReceipt?> = _receipt.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    // Map<ItemDescription, Map<UserId, IsSelected>>
    private val _itemSplits = MutableStateFlow<Map<String, Map<Int, Boolean>>>(emptyMap())
    val itemSplits: StateFlow<Map<String, Map<Int, Boolean>>> = _itemSplits.asStateFlow()

    private val _splitTotal = MutableStateFlow(0.0)
    val splitTotal: StateFlow<Double> = _splitTotal.asStateFlow()

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
        }
    }

    fun parseOcrText(text: String) {
        val parsedReceipt = LidlReceiptParser.parse(text)
        _receipt.value = parsedReceipt
        val initialSplits = parsedReceipt.items.associate { item ->
            val userSplits = _users.value.associate { user -> user.id to false }
            item.description to userSplits
        }
        _itemSplits.value = initialSplits
        calculateSplitTotal()
    }

    fun toggleSplit(itemDescription: String, userId: Int) {
        _itemSplits.update { currentSplits ->
            val updatedItemSplits = currentSplits[itemDescription]?.toMutableMap()
            if (updatedItemSplits != null) {
                updatedItemSplits[userId] = !(updatedItemSplits[userId] ?: false)
                currentSplits.toMutableMap().apply {
                    this[itemDescription] = updatedItemSplits
                }
            } else {
                currentSplits
            }
        }
        calculateSplitTotal()
    }

    private fun calculateSplitTotal() {
        val items = _receipt.value?.items ?: emptyList()
        val splits = _itemSplits.value

        val userTotals = mutableMapOf<Int, Double>()
        _users.value.forEach { user ->
            userTotals[user.id] = 0.0
        }

        items.forEach { item ->
            val itemSplits = splits[item.description]
            val numberOfPeople = itemSplits?.count { it.value } ?: 0
            val amountPerPerson = if (numberOfPeople > 0) item.amount / numberOfPeople else 0.0

            itemSplits?.forEach { (userId, isSelected) ->
                if (isSelected) {
                    userTotals[userId] = (userTotals[userId] ?: 0.0) + amountPerPerson
                }
            }
        }
        _splitTotal.value = userTotals.values.sum()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras
            ): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                return ReceiptBreakdownViewModel(application) as T
            }
        }
    }
}
