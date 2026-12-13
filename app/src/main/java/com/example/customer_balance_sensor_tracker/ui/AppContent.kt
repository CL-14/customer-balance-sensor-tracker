package com.example.customer_balance_sensor_tracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

// Top-level layout: a two-button tab bar and the screen it selects
@Composable
fun AppContent(modifier: Modifier = Modifier) {
    // 0 = customers, 1 = bitcoin price, saved so rotating the phone keeps the tab
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Captured prices live here, not in the price screen, so they survive switching tabs
    val capturedPrices = remember { mutableStateListOf<Double>() }

    Column(modifier = modifier.fillMaxSize()) {
        // Tab bar: one button per screen, side by side with a small gap
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabButton("Customers", selectedTab == 0) { selectedTab = 0 }
            TabButton("Bitcoin price", selectedTab == 1) { selectedTab = 1 }
        }

        // weight(1f) gives the chosen screen all the remaining height
        if (selectedTab == 0) {
            // Customer form, list and total balance
            CustomerEntryScreen(modifier = Modifier.weight(1f))
        } else {
            // Live bitcoin price, capture button and average
            PriceScreen(captured = capturedPrices, modifier = Modifier.weight(1f))
        }
    }
}

// Filled button for the open tab, outlined button for the other
@Composable
private fun TabButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick) { Text(label) }
    }
}