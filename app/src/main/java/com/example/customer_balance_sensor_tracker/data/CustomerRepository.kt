package com.example.customer_balance_sensor_tracker.data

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

    // Saves a new customer using the next free id and returns it
    suspend fun addCustomer(name: String, location: String, balance: Double): Customer {
        // Reads all customers from the server to find the highest id in use
        val snapshot = customers.get(Source.SERVER).await()
        // getLong reads each document's "id" field; ?: 0L covers a missing field and an empty collection
        val highestId: Long = snapshot.documents.maxOfOrNull { it.getLong("id") ?: 0L } ?: 0L

        // Builds the new customer with the next id
        val customer = Customer(
            id = (highestId + 1).toInt(),
            name = name,
            location = location,
            balance = balance
        )

        // Document id matches the customer id, like the seeded rows
        customers.document(customer.id.toString()).set(customer).await()
        return customer
    }

    // Reads every customer from the server, ordered by id
    suspend fun getAllCustomers(): List<Customer> {
        // Source.SERVER makes failures throw instead of returning stale cached data
        val snapshot = customers.get(Source.SERVER).await()
        // Converts each document into a Customer object using its field names
        return snapshot.toObjects(Customer::class.java).sortedBy { it.id }
    }
}