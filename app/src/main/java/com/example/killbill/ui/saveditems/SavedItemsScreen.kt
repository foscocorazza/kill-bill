package com.example.killbill.ui.saveditems

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SavedItemsScreen(
    viewModel: SavedItemsViewModel = viewModel(factory = SavedItemsViewModel.Factory)
) {
    val savedItems by viewModel.savedItems.collectAsState()
    val synonyms by viewModel.synonyms.collectAsState()
    val splits by viewModel.splits.collectAsState()

    Column {
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(savedItems) { item ->
                Column {
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)) {
                        Text(text = item.canonicalName, modifier = Modifier.weight(1f))
                        IconButton(onClick = { /* TODO: Implement rename */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Rename Item")
                        }
                        IconButton(onClick = { viewModel.deleteSavedItem(item.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Item")
                        }
                    }
                    val itemSynonyms = synonyms[item.id]?.joinToString(", ") { it.synonym }
                    Text(text = "Synonyms: $itemSynonyms", modifier = Modifier.padding(start = 16.dp))
                    val itemSplit = splits[item.id]
                    Text(text = "Split: ${itemSplit?.userIds}", modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        Row {
            Button(onClick = { /* TODO: Implement merge */ }) {
                Text("Merge")
            }
            Button(onClick = { viewModel.nukeAll() }) {
                Text("Nuke All")
            }
        }
    }
}
