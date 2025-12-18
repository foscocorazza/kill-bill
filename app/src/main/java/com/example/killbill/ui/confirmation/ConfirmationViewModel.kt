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
import com.example.killbill.data.model.User
import com.example.killbill.parsers.ParsedItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class ConfirmationViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).userDao()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _splitTotals = MutableStateFlow<Map<String, Double>>(emptyMap())
    val splitTotals: StateFlow<Map<String, Double>> = _splitTotals.asStateFlow()

    private val _total = MutableStateFlow(0.0)
    val total: StateFlow<Double> = _total.asStateFlow()

    init {
        viewModelScope.launch {
            _users.value = userDao.getAll()
            calculateTotals()
        }
    }

    private fun calculateTotals() {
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
            val amountPerPerson = if (numberOfPeople > 0) item.amount / numberOfPeople else 0.0

            itemSplits?.forEach { (userId, isSelected) ->
                if (isSelected) {
                    val user = _users.value.find { it.id == userId }
                    if (user != null) {
                        userTotals[user.name] = (userTotals[user.name] ?: 0.0) + amountPerPerson
                    }
                }
            }
        }
        _splitTotals.value = userTotals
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