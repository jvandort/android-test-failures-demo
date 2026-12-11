package demo.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PricesTest {
    @Test
    fun formatsCents() {
        assertEquals("$4.05", Prices.format(405))
    }
}
