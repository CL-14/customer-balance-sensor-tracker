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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.customer_balance_sensor_tracker.data.calculateTotalBalance
import com.example.customer_balance_sensor_tracker.data.Customer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize

// Form for adding customers, plus the customer list and total balance button
@Composable
fun CustomerEntryScreen(modifier: Modifier = Modifier) {
    // Talks to Firestore; remember keeps one instance across redraws
    val repository = remember { CustomerRepository() }
    // Lets buttons start a coroutine; cancelled automatically when the screen goes away
    val scope = rememberCoroutineScope()

    // Text currently in each box; changing them redraws the screen
    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var balanceText by rememberSaveable { mutableStateOf("") }
    // Result message shown under the buttons
    var status by remember { mutableStateOf("") }
    // Customers shown in the list; replaced whenever we reload from Firestore
    var customers by remember { mutableStateOf(emptyList<Customer>()) }
    // Text shown after pressing the total button
    var totalText by remember { mutableStateOf("") }

    // Loads the list once when the screen first appears
    LaunchedEffect(Unit) {
        try {
            customers = repository.getAllCustomers()
        } catch (e: Exception) {
            status = "Could not load customers: ${e.message}"
        }
    }

    // Error shown under the balance box; stays hidden until the user has typed something
    val balanceError: String? = if (balanceText.isEmpty()) null else validateBalance(balanceText)
    // Save is only enabled when every field is filled and the balance is valid
    val canSave: Boolean =
        name.isNotBlank() && location.isNotBlank() && validateBalance(balanceText) == null

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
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
                        // Reloads the list so the new customer appears
                        customers = repository.getAllCustomers()
                    } catch (e: Exception) {
                        status = "Save failed: ${e.message}"
                    }
                }
            }
        ) {
            Text("Save customer")
        }

        Button(
            onClick = {
                scope.launch {
                    try {
                        // Rereads Firestore so the total reflects what is really stored
                        customers = repository.getAllCustomers()
                        val total: Double = calculateTotalBalance(customers)
                        // %.2f prints the number with exactly two decimals
                        totalText = "Total balance: €${"%.2f".format(total)}"
                    } catch (e: Exception) {
                        totalText = "Could not calculate total: ${e.message}"
                    }
                }
            }
        ) {
            Text("Show total balance")
        }

        Text(text = totalText)
        Text(text = status)

        // weight(1f) gives the list all the remaining height so it can scroll
        LazyColumn(modifier = Modifier.weight(1f)) {
            // One row per customer
            items(customers) { customer ->
                Text(
                    text = "${customer.id}  ${customer.name}  ${customer.location}  €${"%.2f".format(customer.balance)}",
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}