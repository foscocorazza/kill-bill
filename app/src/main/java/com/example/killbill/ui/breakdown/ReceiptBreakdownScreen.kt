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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.killbill.parsers.ParsedItem

@Composable
fun ReceiptBreakdownScreen(
    payer: String,
    viewModel: ReceiptBreakdownViewModel = viewModel(factory = ReceiptBreakdownViewModel.Factory),
    ocrText: String,
    onConfirm: (List<ParsedItem>, Map<String, Map<Int, Boolean>>, Double) -> Unit
) {
    val receipt by viewModel.receipt.collectAsState()
    val users by viewModel.users.collectAsState()
    val itemSplits by viewModel.itemSplits.collectAsState()
    val splitTotal by viewModel.splitTotal.collectAsState()

    LaunchedEffect(ocrText) {
        viewModel.parseOcrText(ocrText)
    }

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

        receipt?.let { parsedReceipt ->
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(parsedReceipt.items) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = item.description)
                        Text(text = "%.2f".format(item.amount))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        users.forEach { user ->
                            Checkbox(
                                checked = itemSplits[item.description]?.get(user.id) ?: false,
                                onCheckedChange = { viewModel.toggleSplit(item.description, user.id) }
                            )
                            Text(user.name)
                        }
                    }
                    HorizontalDivider()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val totalFromSplits = splitTotal
            val totalColor = if (totalFromSplits.toFloat() == (parsedReceipt.total?.toFloat() ?: 0f)) Color.Green else Color.Red

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total from splits:", fontWeight = FontWeight.Bold, color = totalColor)
                Text(text = "%.2f".format(totalFromSplits), fontWeight = FontWeight.Bold, color = totalColor)
            }

            parsedReceipt.total?.let {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Receipt total:", fontWeight = FontWeight.Bold)
                    Text(text = "%.2f".format(it), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { 
                    onConfirm(parsedReceipt.items, itemSplits, parsedReceipt.total ?: 0.0)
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
                Text("Processing receipt...")
            }
        }
    }
}
