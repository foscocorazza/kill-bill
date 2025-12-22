package com.example.killbill.ui.breakdown

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.killbill.parsers.ParsedItem

@Composable
fun ReceiptBreakdownScreen(
    payer: String,
    viewModel: ReceiptBreakdownViewModel = viewModel(factory = ReceiptBreakdownViewModel.Factory),
    ocrText: String,
    onConfirm: (List<ParsedItem>, Map<String, Map<Int, Boolean>>, Double, String) -> Unit
) {
    val items by viewModel.items.collectAsState()
    val receipt by viewModel.receipt.collectAsState()
    val users by viewModel.users.collectAsState()
    val itemSplits by viewModel.itemSplits.collectAsState()
    val splitTotal by viewModel.splitTotal.collectAsState()
    val ignoredItems by viewModel.ignoredItems.collectAsState()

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
                items(items) { item ->
                    val isIgnored = ignoredItems.contains(item.description)
                    val isAnyoneSelected = itemSplits[item.description]?.values?.any { it } ?: false
                    
                    val rowColor = when {
                        isIgnored -> Color.Gray.copy(alpha = 0.2f)
                        !isAnyoneSelected -> Color.Red.copy(alpha = 0.1f)
                        else -> Color.Green.copy(alpha = 0.1f)
                    }
                    
                    Column(modifier = Modifier.background(rowColor).padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.description, modifier = Modifier.weight(1f))
                            EditableNumberField(
                                value = item.amount,
                                onValueChange = { viewModel.updateItemAmount(item.description, it) },
                                isEnabled = !isIgnored
                            )
                            item.discount?.let {
                                EditableNumberField(
                                    value = it,
                                    onValueChange = { viewModel.updateItemDiscount(item.description, it) },
                                    isEnabled = !isIgnored,
                                    isDiscount = true
                                )
                            }
                            IconButton(onClick = { viewModel.toggleIgnoreItem(item.description) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Ignore Item")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            users.forEach { user ->
                               // Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = itemSplits[item.description]?.get(user.id) ?: false,
                                        onCheckedChange = { viewModel.toggleSplit(item.description, user.id) },
                                        enabled = !isIgnored
                                    )
                                    Text(user.name.take(3).uppercase())
                                //}
                            }
                            Checkbox(checked = false, onCheckedChange = { viewModel.selectAllForItem(item.description) })
                            Text("ALL")
                        }
                        HorizontalDivider()
                    }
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
                    viewModel.saveSplits()
                    onConfirm(items, itemSplits, parsedReceipt.total ?: 0.0, "unknown")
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

@Composable
private fun EditableNumberField(
    value: Double,
    onValueChange: (String) -> Unit,
    isEnabled: Boolean,
    isDiscount: Boolean = false
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var textValue by remember { mutableStateOf(if (isDiscount && value > 0) "-%.2f".format(value) else "%.2f".format(value)) }
    var isError by remember { mutableStateOf(false) }

    LaunchedEffect(value) {
        val currentValue = textValue.replace(',', '.').toDoubleOrNull()
        if (currentValue != value) {
            textValue = if (isDiscount && value > 0) "-%.2f".format(value) else "%.2f".format(value)
        }
    }

    OutlinedTextField(
        value = textValue,
        onValueChange = { 
            textValue = it 
            isError = it.replace(',', '.').toDoubleOrNull() == null
        },
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                if (!isError) {
                    onValueChange(textValue)
                }
                keyboardController?.hide()
            }
        ),
        modifier = Modifier.width(100.dp),
        enabled = isEnabled
    )
}
