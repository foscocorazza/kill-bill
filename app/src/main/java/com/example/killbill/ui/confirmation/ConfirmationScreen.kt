package com.example.killbill.ui.confirmation

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ConfirmationScreen(
    payer: String,
    viewModel: ConfirmationViewModel = viewModel(factory = ConfirmationViewModel.Factory),
    onScanNext: () -> Unit,
    onFinish: () -> Unit
) {
    val currentReceiptSplitTotals by viewModel.currentReceiptSplitTotals.collectAsState()
    val sessionSplitTotals by viewModel.sessionSplitTotals.collectAsState()
    val total by viewModel.total.collectAsState()
    val users by viewModel.users.collectAsState()

    val totalFromSplits = currentReceiptSplitTotals.values.sum()
    val totalColor = if (totalFromSplits.toFloat() == total.toFloat()) Color.Green else Color.Red

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Confirmation",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(text = "Payer: $payer", fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        // Current Receipt Breakdown
        Text(text = "Current Receipt Breakdown", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(users) { user ->
                val amountOwed = currentReceiptSplitTotals[user.name] ?: 0.0
                if (user.name != payer) { // Don't show the payer's own split
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${user.name} owes $payer")
                        Text(text = "%.2f".format(amountOwed))
                    }
                    HorizontalDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Total from splits:", fontWeight = FontWeight.Bold, color = totalColor)
            Text(text = "%.2f".format(totalFromSplits), fontWeight = FontWeight.Bold, color = totalColor)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Receipt total:", fontWeight = FontWeight.Bold)
            Text(text = "%.2f".format(total), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Session Breakdown
        Text(text = "Session Total Breakdown", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(users) { user ->
                val sessionAmountOwed = sessionSplitTotals[user.name] ?: 0.0
                val currentReceiptAmountOwed = currentReceiptSplitTotals[user.name] ?: 0.0
                if (user.name != payer) { // Don't show the payer's own split
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${user.name} owes $payer")
                        Text(text = "%.2f".format(sessionAmountOwed+currentReceiptAmountOwed))
                    }
                    HorizontalDivider()
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { viewModel.finishSession(onFinish) }) {
                Text("Finish Session")
            }
            Button(onClick = { viewModel.saveReceiptAndContinue(onScanNext) }) {
                Text("Scan Next Receipt")
            }
        }
    }
}
