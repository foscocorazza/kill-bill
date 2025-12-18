package com.example.killbill.ui.breakdown

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.killbill.data.mock.Item

@Composable
fun ReceiptBreakdownScreen(
    payer: String,
    viewModel: ReceiptBreakdownViewModel = viewModel(factory = ReceiptBreakdownViewModel.Factory),
    onConfirm: (List<Item>, Map<String, Map<Int, Boolean>>, Double) -> Unit
) {
    val receipt by viewModel.receipt.collectAsState()
    val users by viewModel.users.collectAsState()
    val itemSplits by viewModel.itemSplits.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Receipt Breakdown",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        receipt?.let { mockReceipt ->
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(mockReceipt.items) { (description, amount) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = description)
                        Text(text = "%.2f".format(amount))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        users.forEach { user ->
                            Checkbox(
                                checked = itemSplits[description]?.get(user.id) ?: false,
                                onCheckedChange = { viewModel.toggleSplit(description, user.id) }
                            )
                            Text(user.name)
                        }
                    }
                    HorizontalDivider()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total", fontWeight = FontWeight.Bold)
                Text(text = "%.2f".format(mockReceipt.total), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    val items = mockReceipt.items.map { Item(it.first, it.second) }
                    onConfirm(items, itemSplits, mockReceipt.total)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Confirm")
            }
        } ?: run {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading receipt...")
            }
        }
    }
}
