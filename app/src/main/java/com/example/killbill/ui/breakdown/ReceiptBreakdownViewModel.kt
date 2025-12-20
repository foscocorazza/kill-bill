package com.example.killbill.ui.breakdown

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.ItemSplit
import com.example.killbill.data.model.User
import com.example.killbill.parsers.LidlReceiptParser
import com.example.killbill.parsers.ParsedItem
import com.example.killbill.parsers.ParsedReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReceiptBreakdownViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()
    private val splitDao = AppDatabase.getDatabase(application).splitDao()
    private val receiptParser = LidlReceiptParser(splitDao)

    private val _receipt = MutableStateFlow<ParsedReceipt?>(null)
    val receipt: StateFlow<ParsedReceipt?> = _receipt.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _items = MutableStateFlow<List<ParsedItem>>(emptyList())
    val items: StateFlow<List<ParsedItem>> = _items.asStateFlow()

    private val _itemSplits = MutableStateFlow<Map<String, Map<Int, Boolean>>>(emptyMap())
    val itemSplits: StateFlow<Map<String, Map<Int, Boolean>>> = _itemSplits.asStateFlow()

    private val _ignoredItems = MutableStateFlow<Set<String>>(emptySet())
    val ignoredItems: StateFlow<Set<String>> = _ignoredItems.asStateFlow()

    private val _splitTotal = MutableStateFlow(0.0)
    val splitTotal: StateFlow<Double> = _splitTotal.asStateFlow()

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
        }
    }

    fun parseOcrText(text: String) {
        viewModelScope.launch {
            val parsedReceipt = receiptParser.parse(text)
            _receipt.value = parsedReceipt
            _items.value = parsedReceipt.items
            val initialSplits = mutableMapOf<String, Map<Int, Boolean>>()
            for (item in parsedReceipt.items) {
                val savedSplit = item.savedItemId?.let { splitDao.getSplit(it) }
                if (savedSplit != null) {
                    val userIds = savedSplit.userIds.split(",").mapNotNull { it.toIntOrNull() }.toSet()
                    initialSplits[item.description] = _users.value.associate { it.id to userIds.contains(it.id) }
                } else {
                    initialSplits[item.description] = _users.value.associate { it.id to false }
                }
            }
            _itemSplits.value = initialSplits
            calculateSplitTotal()
        }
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

    fun updateItemAmount(itemDescription: String, newAmount: String) {
        val amount = newAmount.replace(',', '.').toDoubleOrNull() ?: 0.0
        _items.update { currentItems ->
            currentItems.map {
                if (it.description == itemDescription) {
                    it.copy(amount = amount)
                } else {
                    it
                }
            }
        }
        calculateSplitTotal()
    }

    fun updateItemDiscount(itemDescription: String, newDiscount: String) {
        val amount = newDiscount.replace(',', '.').toDoubleOrNull() ?: 0.0
        _items.update { currentItems ->
            currentItems.map {
                if (it.description == itemDescription) {
                    it.copy(discount = amount)
                } else {
                    it
                }
            }
        }
        calculateSplitTotal()
    }

    fun toggleIgnoreItem(itemDescription: String) {
        _ignoredItems.update { currentIgnored ->
            if (currentIgnored.contains(itemDescription)) {
                currentIgnored - itemDescription
            } else {
                currentIgnored + itemDescription
            }
        }
        calculateSplitTotal()
    }

    fun selectAllForItem(itemDescription: String) {
        _itemSplits.update { currentSplits ->
            val itemSpecificSplits = currentSplits[itemDescription]
            if (itemSpecificSplits != null) {
                val allSelected = itemSpecificSplits.values.all { it }
                val newSplits = itemSpecificSplits.mapValues { !allSelected }
                currentSplits.toMutableMap().apply {
                    this[itemDescription] = newSplits
                }
            } else {
                currentSplits
            }
        }
        calculateSplitTotal()
    }

    public fun saveSplits() {
        viewModelScope.launch {
            _itemSplits.value.forEach { (description, split) ->
                val item = _items.value.find { it.description == description }
                if (item?.savedItemId != null) {
                    val userIds = split.filter { it.value }.keys.joinToString(",")
                    splitDao.insertSplit(ItemSplit(item.savedItemId, userIds))
                }
            }
        }
    }

    private fun calculateSplitTotal() {
        val items = _items.value
        val splits = _itemSplits.value
        val ignored = _ignoredItems.value

        val userTotals = mutableMapOf<Int, Double>()
        _users.value.forEach { user ->
            userTotals[user.id] = 0.0
        }

        items.forEach { item ->
            if (!ignored.contains(item.description)) {
                val itemSplits = splits[item.description]
                val numberOfPeople = itemSplits?.count { it.value } ?: 0
                val finalAmount = item.amount + (item.discount ?: 0.0)
                val amountPerPerson = if (numberOfPeople > 0) finalAmount / numberOfPeople else 0.0

                itemSplits?.forEach { (userId, isSelected) ->
                    if (isSelected) {
                        userTotals[userId] = (userTotals[userId] ?: 0.0) + amountPerPerson
                    }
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
