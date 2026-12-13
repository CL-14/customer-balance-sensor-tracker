package com.example.customer_balance_sensor_tracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Tests validateBalance: valid balances must return null, invalid ones must return the right message
class CustomerValidationTest {

    // A plain positive number is accepted
    @Test
    fun `whole positive number is valid`() {
        assertNull(validateBalance("100"))
    }

    // A positive number with decimals is accepted
    @Test
    fun `positive decimal is valid`() {
        assertNull(validateBalance("75.50"))
    }

    // Spaces around the number are ignored
    @Test
    fun `surrounding spaces are ignored`() {
        assertNull(validateBalance("  25  "))
    }

    // The brief requires a positive balance, so zero is rejected
    @Test
    fun `zero is rejected`() {
        assertEquals("Balance must be greater than 0", validateBalance("0"))
    }

    // Negative amounts are numeric but not positive
    @Test
    fun `negative number is rejected`() {
        assertEquals("Balance must be greater than 0", validateBalance("-5"))
    }

    // Letters are not numeric
    @Test
    fun `letters are rejected`() {
        assertEquals("Balance must be a number", validateBalance("abc"))
    }

    // Text that Kotlin would still parse as a Double must not slip through
    @Test
    fun `NaN and scientific notation are rejected`() {
        assertEquals("Balance must be a number", validateBalance("NaN"))
        assertEquals("Balance must be a number", validateBalance("1e5"))
    }

    // Empty and blank input count as missing
    @Test
    fun `empty and blank input is rejected`() {
        assertEquals("Balance is required", validateBalance(""))
        assertEquals("Balance is required", validateBalance("   "))
    }
}