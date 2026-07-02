package pt.unl.fct.iadi.airportmanagement.airline.service

import org.junit.jupiter.api.BeforeEach
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import pt.unl.fct.iadi.airportmanagement.airline.model.Airline
import pt.unl.fct.iadi.airportmanagement.airline.repository.AircraftTypeRepository
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TestAirlineService {


    private val aircraftTypeRepository = mock(AircraftTypeRepository::class.java)

    private lateinit var airlineService: AirlineService

    @BeforeEach
    fun setup() {
        airlineService = AirlineService(
            aircraftTypeRepository
        )
    }

    @Test
    fun `verifyAircraftType should return true when repository finds a match`() {
        val iata = "TP"
        val id = UUID.randomUUID()

        val mockAircraftType = mock(AircraftType::class.java)

        whenever(aircraftTypeRepository.findByIdAndAirlineIataCode(id, iata))
            .thenReturn(mockAircraftType)

        val result = airlineService.verifyAircraftType(iata, id)

        assertTrue(
            result,
            "Should return true when aircraft type is found"
        )
    }

    @Test
    fun `verifyAircraftType should return false when repository returns null`() {
        // Arrange
        val iata = "TP"
        val id = UUID.randomUUID()

        whenever(aircraftTypeRepository.findByIdAndAirlineIataCode(id, iata))
            .thenReturn(null)

        val result = airlineService.verifyAircraftType(iata, id)

        assertFalse(
            result,
            "Should return false when aircraft type is not found"
        )
    }

    @Test
    fun `getAllAircraftTypes should return all aircraft types`() {
        val iata = "TP"
        val airline = Airline(iata, "TAP Air Portugal")
        val aircraftType = AircraftType(UUID.randomUUID(), "A320", airline)

        val mockAircraftTypes = mutableListOf(aircraftType)

        whenever(aircraftTypeRepository.findAllByAirlineIataCode(iata))
            .thenReturn(mockAircraftTypes)

        val result = airlineService.getAllAircraftTypes(iata)
        assertTrue(result.isNotEmpty(), "Should return a non-empty list of aircraft types")
    }
}
