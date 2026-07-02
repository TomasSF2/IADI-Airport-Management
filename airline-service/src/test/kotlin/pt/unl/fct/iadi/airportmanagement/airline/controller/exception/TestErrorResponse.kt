package pt.unl.fct.iadi.airportmanagement.airline.controller.exception

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class TestErrorResponse {

    @Test
    fun `ErrorResponse should hold correct values`() {
        val error = ErrorResponse(
            error = "Not Found",
            message = "Airline not found"
        )

        assertEquals("Not Found", error.error)
        assertEquals("Airline not found", error.message)
    }
}