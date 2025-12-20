package com.example.killbill.ui.saveditems

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.killbill.data.AppDatabase
import com.example.killbill.data.model.ItemSplit
import com.example.killbill.data.model.ItemSynonym
import com.example.killbill.data.model.SavedItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SavedItemsViewModel(application: Application) : AndroidViewModel(application) {

    private val splitDao = AppDatabase.getDatabase(application).splitDao()

    private val _savedItems = MutableStateFlow<List<SavedItem>>(emptyList())
    val savedItems: StateFlow<List<SavedItem>> = _savedItems.asStateFlow()

    private val _synonyms = MutableStateFlow<Map<Long, List<ItemSynonym>>>(emptyMap())
    val synonyms: StateFlow<Map<Long, List<ItemSynonym>>> = _synonyms.asStateFlow()

    private val _splits = MutableStateFlow<Map<Long, ItemSplit?>>(emptyMap())
    val splits: StateFlow<Map<Long, ItemSplit?>> = _splits.asStateFlow()

    init {
        loadSavedItems()
    }

    private fun loadSavedItems() {
        viewModelScope.launch {
            val items = splitDao.getAllSavedItems()
            _savedItems.value = items
            val synonymMap = mutableMapOf<Long, List<ItemSynonym>>()
            val splitMap = mutableMapOf<Long, ItemSplit?>()
            items.forEach { item ->
                synonymMap[item.id] = splitDao.getSynonymsForItem(item.id)
                splitMap[item.id] = splitDao.getSplit(item.id)
            }
            _synonyms.value = synonymMap
            _splits.value = splitMap
        }
    }

    fun deleteSavedItem(id: Long) {
        viewModelScope.launch {
            splitDao.deleteSavedItem(id)
            loadSavedItems()
        }
    }

    fun mergeItems(ids: List<Long>) {
        viewModelScope.launch {
            if (ids.size < 2) return@launch
            val toItemId = ids.first()
            val fromItemIds = ids.drop(1)
            fromItemIds.forEach { fromItemId ->
                splitDao.mergeItems(fromItemId, toItemId)
            }
            loadSavedItems()
        }
    }

    fun nukeAll() {
        viewModelScope.launch {
            splitDao.nukeAll()
            loadSavedItems()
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
                return SavedItemsViewModel(application) as T
            }
        }
    }
}
