package pt.unl.fct.iadi.airportmanagement.flight.config

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.flight.model.Airport
import pt.unl.fct.iadi.airportmanagement.flight.model.Amenity
import pt.unl.fct.iadi.airportmanagement.flight.model.Flight
import pt.unl.fct.iadi.airportmanagement.flight.repository.AirportRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.AmenityRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.FlightRepository
import java.util.*

class TestInitialDataConfig {

    @Test
    fun `initDatabase should save data when repositories are empty`() {
        val flightRepository: FlightRepository = mock()
        val airportRepository: AirportRepository = mock()
        val amenityRepository: AmenityRepository = mock()

        whenever(airportRepository.count()).thenReturn(0L)
        whenever(amenityRepository.count()).thenReturn(0L)
        whenever(flightRepository.count()).thenReturn(0L)

        whenever(airportRepository.findById("LIS"))
            .thenReturn(Optional.of(Airport("LIS", "", "", "")))
        whenever(airportRepository.findById("MAD"))
            .thenReturn(Optional.of(Airport("MAD", "", "", "")))
        whenever(airportRepository.findById("CDG"))
            .thenReturn(Optional.of(Airport("CDG", "", "", "")))
        whenever(airportRepository.findById("BCN"))
            .thenReturn(Optional.of(Airport("BCN", "", "", "")))
        whenever(airportRepository.findById("FRA"))
            .thenReturn(Optional.of(Airport("FRA", "", "", "")))

        val amenity = Amenity(UUID.randomUUID(), "WiFi", "")
        whenever(amenityRepository.findAll()).thenReturn(listOf(amenity))

        val config = InitialDataConfig(flightRepository, airportRepository, amenityRepository)
        val runner = config.initDatabase()
        runner.run(null)

        verify(airportRepository).saveAll(any<List<Airport>>())
        verify(amenityRepository).saveAll(any<List<Amenity>>())
        verify(flightRepository).saveAll(any<List<Flight>>())
    }

    @Test
    fun `initDatabase should not save data when repositories are not empty`() {
        val flightRepository: FlightRepository = mock()
        val airportRepository: AirportRepository = mock()
        val amenityRepository: AmenityRepository = mock()

        whenever(airportRepository.count()).thenReturn(10L)
        whenever(amenityRepository.count()).thenReturn(10L)
        whenever(flightRepository.count()).thenReturn(10L)

        val config = InitialDataConfig(flightRepository, airportRepository, amenityRepository)
        val runner = config.initDatabase()
        runner.run(null)

        verify(airportRepository, never()).saveAll(any<List<Airport>>())
        verify(amenityRepository, never()).saveAll(any<List<Amenity>>())
        verify(flightRepository, never()).saveAll(any<List<Flight>>())
    }
}
