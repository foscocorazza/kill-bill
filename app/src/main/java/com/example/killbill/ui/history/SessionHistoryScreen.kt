package com.example.killbill.ui.history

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SessionHistoryScreen(
    viewModel: SessionHistoryViewModel = viewModel(factory = SessionHistoryViewModel.Factory),
    onContinueSession: (Long, String) -> Unit
) {
    val sessions by viewModel.sessions.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(sessions) { sessionDetails ->
            SessionHistoryItem(
                sessionDetails = sessionDetails,
                onReopen = { viewModel.reopenSession(sessionDetails.session.id) },
                onContinue = { onContinueSession(sessionDetails.session.id, sessionDetails.payer.name) },
                onDelete = { viewModel.deleteSession(sessionDetails.session) }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun SessionHistoryItem(
    sessionDetails: SessionDetails,
    onReopen: () -> Unit,
    onContinue: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Session from ${sdf.format(sessionDetails.session.creationDate)}".toUpperCase(Locale.getDefault()),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(text = "Payer: ${sessionDetails.payer.name}", style = MaterialTheme.typography.bodyLarge)
            val statusColor = when (sessionDetails.session.status) {
                "ongoing" -> MaterialTheme.colorScheme.primary
                "concluded" -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.error
            }
            Text(
                text = "Status: ${sessionDetails.session.status}",
                color = statusColor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            sessionDetails.totals.forEach { (userName, total) ->
                if (userName != sessionDetails.payer.name) {
                     Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "$userName owes ${sessionDetails.payer.name}", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "%.2f".format(total), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                if (sessionDetails.session.status == "concluded") {
                    Button(onClick = onReopen) {
                        Text("Reopen".toUpperCase(Locale.getDefault()))
                    }
                } else {
                    Button(onClick = onContinue) {
                        Text("Continue".toUpperCase(Locale.getDefault()))
                    }
                }
                Button(onClick = onDelete) {
                    Text("Delete".toUpperCase(Locale.getDefault()))
                }
            }
        }
    }
}
