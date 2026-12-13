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
import androidx.compose.foundation.layout.Arrangement
import com.example.customer_balance_sensor_tracker.data.calculateAverage
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Row

// Shows the live bitcoin price and lets the user refresh it, capture readings, and prints their average
@Composable
fun PriceScreen(captured: MutableList<Double>, modifier: Modifier = Modifier) {
    // Lets the buttons start a coroutine
    val scope = rememberCoroutineScope()

    // Latest reading
    var price by remember { mutableStateOf<Double?>(null) }
    // Error text shown when a download fails
    var status by remember { mutableStateOf("") }
    // True while a request is running
    var loading by remember { mutableStateOf(false) }

    // Downloads one reading, updates the screen, and returns the value, null if the download failed
    suspend fun readPrice(): Double? {
        loading = true
        try {
            val value: Double = PriceApi.fetchBitcoinPriceEur()
            price = value
            status = ""
            return value
        } catch (e: Exception) {
            status = "Could not read price: ${e.message}"
            return null
        } finally {
            loading = false
        }
    }

    // Takes a first reading when the tab opens
    LaunchedEffect(Unit) { readPrice() }

    // Copy needed because Kotlin can't check a state variable for null directly
    val current: Double? = price
    val shown: String = if (current == null) "No reading yet" else "€%,.2f".format(current)

    // Average of everything captured
    val average: Double? = calculateAverage(captured)
    val averageText: String =
        if (average == null) "Average: no captures yet"
        else "Average of ${captured.size} captures: €%,.2f".format(average)

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Bitcoin price in EUR (live)")
        Text(text = shown)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Shows a new price without saving it
            Button(
                enabled = !loading,
                onClick = { scope.launch { readPrice() } }
            ) {
                Text("Refresh")
            }
            // Downloads a fresh price and saves it in the captured list
            Button(
                enabled = !loading,
                onClick = {
                    scope.launch {
                        val value: Double? = readPrice()
                        // Only saves when the download worked
                        if (value != null) captured.add(value)
                    }
                }
            ) {
                Text("Capture price")
            }
        }

        Text(text = status)
        // The average is printed here and updates after every capture
        Text(text = averageText)

        // weight(1f) gives the list the remaining height so it can scroll
        LazyColumn(modifier = Modifier.weight(1f)) {
            // One row per captured value, numbered from 1
            itemsIndexed(captured) { index, value ->
                Text(
                    text = "${index + 1}.  €%,.2f".format(value),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}