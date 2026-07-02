package pt.unl.fct.iadi.airportmanagement.airline.controller.dto

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import pt.unl.fct.iadi.airportmanagement.airline.model.Airline
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestAirlineDTO {

    @Test
    fun `Airline toDTO should map all fields correctly including aircraft list`() {
        val aircraftId = UUID.randomUUID()
        val airline = Airline(iataCode = "AF", name = "Air France")

        val aircraftType = AircraftType(
            id = aircraftId,
            modelName = "Airbus A350",
            airline = airline
        )
        airline.aircraftTypes.add(aircraftType)

        val dto = airline.toDTO()

        assertEquals("AF", dto.iataCode)
        assertEquals("Air France", dto.name)
        assertEquals(1, dto.aircraftTypes.size)
        assertEquals(aircraftId.toString(), dto.aircraftTypes[0].id)
        assertEquals("Airbus A350", dto.aircraftTypes[0].modelName)
    }

    @Test
    fun `Airline toDTO should handle empty aircraft list`() {
        val airline = Airline(iataCode = "LH", name = "Lufthansa")

        val dto = airline.toDTO()

        assertTrue(dto.aircraftTypes.isEmpty(),)
    }

    @Test
    fun `AircraftTypeSummaryDTO should handle null ID`() {
        val dto = AircraftTypeSummaryDTO(
            id = null,
            modelName = "Unknown"
        )

        assertNull(dto.id)
        assertEquals("Unknown", dto.modelName)
    }
}