package com.example.killbill.ui.newsession

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.killbill.data.ImageSourceManager
import com.example.killbill.ui.theme.KillBillTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSessionScreen(
    onStartSession: (String) -> Unit,
    onManageItems: () -> Unit,
    onShowHistory: () -> Unit,
    viewModel: NewSessionViewModel
) {
    val payers by viewModel.payers.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var selectedPayer by remember { mutableStateOf(payers.firstOrNull()?.name ?: "") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(KillBillTheme.colorScheme.primary)
                    .border(
                        width = 2.dp,
                        color = KillBillTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Start a New Session".toUpperCase(),
                        style = KillBillTheme.typography.headlineMedium,
                        color = KillBillTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                    ) {
                        TextField(
                            modifier = Modifier.menuAnchor(),
                            readOnly = true,
                            value = selectedPayer,
                            onValueChange = {},
                            label = { Text("Who is paying?") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.textFieldColors(
                                focusedIndicatorColor = KillBillTheme.colorScheme.secondary,
                                unfocusedIndicatorColor = KillBillTheme.colorScheme.secondary
                            ),
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                        ) {
                            payers.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption.name) },
                                    onClick = {
                                        selectedPayer = selectionOption.name
                                        expanded = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onStartSession(selectedPayer) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = selectedPayer.isNotEmpty()
                    ) {
                        Text("Start Session".toUpperCase())
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var imageSource by remember { mutableStateOf(ImageSourceManager.getImageSource(context)) }

            Text("Scan receipts using:", style = KillBillTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = imageSource == ImageSourceManager.SOURCE_CAMERA,
                    onClick = { 
                        imageSource = ImageSourceManager.SOURCE_CAMERA
                        ImageSourceManager.setImageSource(context, imageSource)
                    }
                )
                Text("Camera")
                RadioButton(
                    selected = imageSource == ImageSourceManager.SOURCE_GALLERY,
                    onClick = { 
                        imageSource = ImageSourceManager.SOURCE_GALLERY
                        ImageSourceManager.setImageSource(context, imageSource)
                    }
                )
                Text("Gallery")
                RadioButton(
                    selected = imageSource == ImageSourceManager.SOURCE_CHOOSE,
                    onClick = { 
                        imageSource = ImageSourceManager.SOURCE_CHOOSE
                        ImageSourceManager.setImageSource(context, imageSource)
                     }
                )
                Text("Choose")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = onManageItems) {
                Text("Manage Items".toUpperCase())
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onShowHistory) {
                Text("Session History".toUpperCase())
            }
        }
    }
}