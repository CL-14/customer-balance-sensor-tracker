package com.example.customer_balance_sensor_tracker.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.customer_balance_sensor_tracker.data.CustomerRepository
import com.example.customer_balance_sensor_tracker.data.validateBalance
import kotlinx.coroutines.launch

// Form for adding a customer to Firestore
@Composable
fun CustomerEntryScreen(modifier: Modifier = Modifier) {
    // Talks to Firestore; remember keeps one instance across redraws
    val repository = remember { CustomerRepository() }
    // Lets the Save button start a coroutine; cancelled automatically when the screen goes away
    val scope = rememberCoroutineScope()

    // Text currently in each box; changing them redraws the screen
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var balanceText by rememberSaveable { mutableStateOf("") }
    // Result message shown under the button
    var status by remember { mutableStateOf("") }

    // Error shown under the balance box; stays hidden until the user has typed something
    val balanceError: String? = if (balanceText.isEmpty()) null else validateBalance(balanceText)
    // Save is only enabled when every field is filled and the balance is valid
    val canSave: Boolean =
        name.isNotBlank() && location.isNotBlank() && validateBalance(balanceText) == null

    Column(modifier = modifier.padding(16.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = balanceText,
            onValueChange = { balanceText = it },
            label = { Text("Balance") },
            // Turns the box red when the balance is invalid
            isError = balanceError != null,
            // Shows the validation message under the box
            supportingText = { if (balanceError != null) Text(balanceError) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            enabled = canSave,
            onClick = {
                // Launches the save so the screen stays responsive while Firestore answers
                scope.launch {
                    try {
                        // toDouble() is safe here because validation already passed
                        val saved = repository.addCustomer(
                            name.trim(),
                            location.trim(),
                            balanceText.trim().toDouble()
                        )
                        status = "Saved customer ${saved.id}: ${saved.name}"
                        // Clears the form for the next entry
                        name = ""
                        location = ""
                        balanceText = ""
                    } catch (e: Exception) {
                        status = "Save failed: ${e.message}"
                    }
                }
            }
        ) {
            Text("Save customer")
        }

        Text(text = status)
    }
}