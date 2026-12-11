package com.example.customer_balance_sensor_tracker.data

// One customer row. Default values give Firestore the empty constructor it needs to rebuild objects from documents
data class Customer(
    // Customer number from the brief (1-4)
    val id: Int = 0,
    val name: String = "",
    val location: String = "",
    // Double is fine for coursework; real money code would store whole cents as Long to avoid rounding errors
    val balance: Double = 0.0
)