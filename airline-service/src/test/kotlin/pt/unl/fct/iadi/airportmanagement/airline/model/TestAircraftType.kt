package pt.unl.fct.iadi.airportmanagement.airline.model

import org.hibernate.validator.internal.util.Contracts.assertTrue
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TestAircraftType {

    @Test
    fun `AircraftType should generate ID when null during PrePersist`() {
        val aircraftType = AircraftType(
            modelName = "Boeing 737",
            airline = null // airline is not relevant for this test
        )

        assertNull(aircraftType.id)

        aircraftType.generateId()

        assertNotNull(aircraftType.id)
    }

    @Test
    fun `AircraftType should NOT overwrite existing ID during PrePersist`() {
        val existingId = UUID.randomUUID()
        val aircraftType = AircraftType(
            id = existingId,
            modelName = "Boeing 737",
            airline = null
        )

        // trigger
        aircraftType.generateId()

        assertEquals(existingId, aircraftType.id)
    }
}