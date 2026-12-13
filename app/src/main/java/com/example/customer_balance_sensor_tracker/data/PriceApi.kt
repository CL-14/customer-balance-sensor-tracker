package com.example.customer_balance_sensor_tracker.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// Reads the live bitcoin price in euro from Coinbase's public price endpoint
object PriceApi {

    // Spot price of one bitcoin in euro, public endpoint
    private const val ENDPOINT = "https://api.coinbase.com/v2/prices/BTC-EUR/spot"

    // Downloads the current price
    suspend fun fetchBitcoinPriceEur(): Double = withContext(Dispatchers.IO) {
        // Opens a connection to the URL
        val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            // Gives up after 10 seconds
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            // 200 means success
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Server returned ${connection.responseCode}")
            }

            // Reads the whole response body as text
            val body: String = connection.inputStream.bufferedReader().use { it.readText() }
            // The JSON amount arrives as text, so it is converted to a number
            JSONObject(body).getJSONObject("data").getString("amount").toDouble()
        } finally {
            // Always frees the connection
            connection.disconnect()
        }
    }
}