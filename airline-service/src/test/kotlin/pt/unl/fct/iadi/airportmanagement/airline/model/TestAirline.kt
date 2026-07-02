package pt.unl.fct.iadi.airportmanagement.airline.model;

import org.junit.jupiter.api.Test;
import kotlin.test.assertEquals

class TestAirline {

    @Test
    fun `Airline should maintain name and iataCode`() {
        val airline = Airline("TP", "TAP Air Portugal")

        assertEquals("TP", airline.iataCode)
        assertEquals("TAP Air Portugal", airline.name)

        airline.name = "Air France"
        assertEquals("Air France", airline.name)
    }
}
