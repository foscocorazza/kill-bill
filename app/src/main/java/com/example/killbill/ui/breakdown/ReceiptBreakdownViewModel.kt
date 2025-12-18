package com.example.killbill.ui.breakdown

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.mock.MockDataProvider
import com.example.killbill.data.mock.MockReceipt
import com.example.killbill.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReceiptBreakdownViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()

    private val _receipt = MutableStateFlow<MockReceipt?>(null)
    val receipt: StateFlow<MockReceipt?> = _receipt.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    // Map<ItemDescription, Map<UserId, IsSelected>>
    private val _itemSplits = MutableStateFlow<Map<String, Map<Int, Boolean>>>(emptyMap())
    val itemSplits: StateFlow<Map<String, Map<Int, Boolean>>> = _itemSplits.asStateFlow()

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
            loadMockReceipt()
        }
    }

    private fun loadMockReceipt() {
        val mockReceipt = MockDataProvider.getMockReceipt()
        _receipt.value = mockReceipt
        // Initialize splits
        val initialSplits = mockReceipt.items.associate { (description, _) ->
            val userSplits = _users.value.associate { user -> user.id to false }
            description to userSplits
        }
        _itemSplits.value = initialSplits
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