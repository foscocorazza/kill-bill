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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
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
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Session from ${sdf.format(sessionDetails.session.creationDate)}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(text = "Payer: ${sessionDetails.payer.name}")
            val statusColor = when (sessionDetails.session.status) {
                "ongoing" -> Color.Yellow
                "concluded" -> Color.Green
                else -> Color.Red
            }
            Text(
                text = "Status: ${sessionDetails.session.status}",
                color = statusColor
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
                        Text(text = "$userName owes ${sessionDetails.payer.name}")
                        Text(text = "%.2f".format(total))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                if (sessionDetails.session.status == "concluded") {
                    Button(onClick = onReopen) {
                        Text("Reopen")
                    }
                } else {
                    Button(onClick = onContinue) {
                        Text("Continue")
                    }
                }
                Button(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}
