package com.example.customer_balance_sensor_tracker.data

// Mean of the values: total divided by how many there are; null for an empty list since dividing by zero has no answer
fun calculateAverage(values: List<Double>): Double? {
    // Nothing captured yet
    if (values.isEmpty()) return null
    // sum() adds every value; size is how many values there are
    return values.sum() / values.size
}