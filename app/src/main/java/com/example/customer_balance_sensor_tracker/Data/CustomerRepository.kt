package com.example.customer_balance_sensor_tracker.Data

import com.example.customer_balance_sensor_tracker.data.Customer
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.Source
class CustomerRepository {

    // Entry point to the Firestore database
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    // The "customers" collection, created automatically on first write
    private val customers = db.collection("customers")

    // The four starting rows required by the brief
    private val initialCustomers: List<Customer> = listOf(
        Customer(1, "ABC", "Dublin", 100.00),
        Customer(2, "XYZ", "Dublin", 200.00),
        Customer(3, "DEF", "Cork", 50.00),
        Customer(4, "HIJ", "Limerick", 500.00)
    )

    // Inserts the starting rows once; skipping when data exists stops restarts from overwriting edited balances
    suspend fun seedIfEmpty() {
        // Forces a real server read so offline or denied access throws instead of silently reading the empty local cache
        val existing = customers.limit(1).get(Source.SERVER).await()
        if (!existing.isEmpty) return

        // Groups the writes so all four succeed or none do
        val batch = db.batch()
        for (customer in initialCustomers) {
            // Document id = customer id, so each customer has a fixed address ("1".."4")
            batch.set(customers.document(customer.id.toString()), customer)
        }
        // Sends the batch and waits for Firestore to confirm
        batch.commit().await()
    }
}