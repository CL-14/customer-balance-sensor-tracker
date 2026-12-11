package com.example.customer_balance_sensor_tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.customer_balance_sensor_tracker.ui.theme.CustomerbalancesensortrackerTheme
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.customer_balance_sensor_tracker.Data.CustomerRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Starts a coroutine tied to this screen; await() suspends it without blocking the UI
        lifecycleScope.launch {
            try {
                CustomerRepository().seedIfEmpty()
                Log.d("CustomerSeed", "Seed check finished")
            } catch (e: Exception) {
                // Logged so rule or network problems show up in Logcat instead of failing silently
                Log.e("CustomerSeed", "Seeding failed", e)
            }
        }
        setContent {
            CustomerbalancesensortrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CustomerbalancesensortrackerTheme {
        Greeting("Android")
    }
}