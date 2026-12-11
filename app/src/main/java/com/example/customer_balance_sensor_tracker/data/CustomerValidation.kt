package com.example.customer_balance_sensor_tracker.data

// Matches an optional minus, digits, and an optional decimal part; rejects letters, "NaN", "1e5" and "1f"
private val numberPattern = Regex("-?\\d+(\\.\\d+)?")

// Checks the balance text from the form; returns an error message, or null when the balance is valid
fun validateBalance(input: String): String? {
    // Removes accidental spaces around the text
    val text = input.trim()

    // Nothing typed
    if (text.isEmpty()) return "Balance is required"

    // Must look like a plain number
    if (!numberPattern.matches(text)) return "Balance must be a number"

    // Safe to convert now; zero and negatives are rejected because the brief requires a positive balance
    if (text.toDouble() <= 0.0) return "Balance must be greater than 0"

    // No problems found
    return null
}