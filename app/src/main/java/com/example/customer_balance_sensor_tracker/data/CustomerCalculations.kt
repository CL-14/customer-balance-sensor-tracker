package com.example.customer_balance_sensor_tracker.data

// Adds up the balance of every customer in the list; an empty list gives 0.0
fun calculateTotalBalance(customers: List<Customer>): Double {
    return customers.sumOf { it.balance }
}