package com.example.customer_balance_sensor_tracker.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.customer_balance_sensor_tracker.data.PriceApi
import kotlinx.coroutines.launch

// Shows the live bitcoin price and lets the user refresh it
@Composable
fun PriceScreen(modifier: Modifier = Modifier) {
    // Lets the Refresh button start a coroutine
    val scope = rememberCoroutineScope()

    // Latest reading
    var price by remember { mutableStateOf<Double?>(null) }
    // Error text shown when a download fails
    var status by remember { mutableStateOf("") }
    // True while a request is running
    var loading by remember { mutableStateOf(false) }

    // Downloads one reading and updates the screen state
    suspend fun readPrice() {
        loading = true
        try {
            price = PriceApi.fetchBitcoinPriceEur()
            status = ""
        } catch (e: Exception) {
            status = "Could not read price: ${e.message}"
        } finally {
            loading = false
        }
    }

    // Takes a first reading when the tab opens
    LaunchedEffect(Unit) { readPrice() }

    // Copy needed because Kotlin can't check a state variable for null directly
    val current: Double? = price
    val shown: String = if (current == null) "No reading yet" else "€%,.2f".format(current)

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Bitcoin price in EUR (live)")
        Text(text = shown)
        Button(
            enabled = !loading,
            onClick = { scope.launch { readPrice() } }
        ) {
            Text("Refresh")
        }
        Text(text = status)
    }
}