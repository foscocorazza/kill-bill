package com.example.killbill.ui.saveditems

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SavedItemsScreen(
    viewModel: SavedItemsViewModel = viewModel(factory = SavedItemsViewModel.Factory)
) {
    val savedItems by viewModel.savedItems.collectAsState()
    val synonyms by viewModel.synonyms.collectAsState()
    val splits by viewModel.splits.collectAsState()
    val selectedIds = remember { mutableStateListOf<Long>() }

    Column {
        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(savedItems) { index, item ->
                val isSelected = selectedIds.contains(item.id)
                val backgroundColor = if (isSelected) {
                    Color.LightGray
                } else if (index % 2 == 0) {
                    Color.Black
                } else {
                    Color.DarkGray
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isSelected) {
                                selectedIds.remove(item.id)
                            } else {
                                selectedIds.add(item.id)
                            }
                        }
                        .background(backgroundColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text(text = item.canonicalName, modifier = Modifier.weight(1f), color = Color.White)
                        IconButton(onClick = { /* TODO: Implement rename */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename Item", tint = Color.White)
                        }
                        IconButton(onClick = { viewModel.deleteSavedItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Item", tint = Color.White)
                        }
                    }
                    val itemSynonyms = synonyms[item.id]?.joinToString(", ") { it.synonym }
                    Text(text = "Synonyms: $itemSynonyms", modifier = Modifier.padding(start = 16.dp), color = Color.White)
                    val itemSplit = splits[item.id]
                    Text(text = "Split: ${itemSplit?.userIds}", modifier = Modifier.padding(start = 16.dp), color = Color.White)
                }
            }
        }
        Row {
            Button(
                onClick = {
                    viewModel.mergeItems(selectedIds.toList())
                    selectedIds.clear()
                },
                enabled = selectedIds.size > 1
            ) {
                Text("Merge")
            }
            Button(onClick = {
                viewModel.nukeAll()
                selectedIds.clear()
            }) {
                Text("Nuke All")
            }
        }
    }
}
