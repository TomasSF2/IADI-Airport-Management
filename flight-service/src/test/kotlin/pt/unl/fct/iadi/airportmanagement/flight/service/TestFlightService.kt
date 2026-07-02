package pt.unl.fct.iadi.airportmanagement.flight.service

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.flight.client.AirlineClient
import pt.unl.fct.iadi.airportmanagement.flight.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightScheduleDTO
import pt.unl.fct.iadi.airportmanagement.flight.model.*
import pt.unl.fct.iadi.airportmanagement.flight.repository.AirportRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.AmenityRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.FlightRepository
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.Optional
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.IntermediateStopDTO
import java.time.LocalDate
import pt.unl.fct.iadi.airportmanagement.flight.controller.exception.DuplicateFlightNumberException

class TestFlightService {

    private val flightRepository = mock<FlightRepository>()
    private val airportRepository = mock<AirportRepository>()
    private val airlineClient = mock<AirlineClient>()
    private val amenityRepository = mock<AmenityRepository>()
    private val journeyClient = mock<JourneyClient>()

    private lateinit var flightService: FlightService

    @BeforeEach
    fun setup() {
        flightService = FlightService(
            flightRepository,
            airportRepository,
            airlineClient,
            amenityRepository,
            journeyClient
        )
    }

    @Test
    fun `createFlight should succeed with valid data`() {
        val dto = createValidFlightDTO()
        val depAirport = Airport("LIS", "Lisbon", "Lisbon", "Portugal")
        val arrAirport = Airport("OPO", "Porto", "Porto", "Portugal")

        whenever(airportRepository.findById("LIS")).thenReturn(Optional.of(depAirport))
        whenever(airportRepository.findById("OPO")).thenReturn(Optional.of(arrAirport))
        whenever(airlineClient.verifyAircraftType(dto.airlineIataCode, dto.aircraftTypeId)).thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(any(), any())).thenReturn(false)
        whenever(amenityRepository.findAllById(any<Set<UUID>>())).thenReturn(emptyList())

        // mock save to return a Flight entity
        val savedFlight = Flight(
            id = UUID.randomUUID(),
            flightNumber = dto.flightNumber,
            airlineIataCode = dto.airlineIataCode,
            aircraftTypeId = dto.aircraftTypeId,
            status = dto.status,
            departureAirport = depAirport,
            arrivalAirport = arrAirport,
            schedule = FlightSchedule(
                id = UUID.randomUUID(),
                plannedDeparture = dto.schedule.plannedDeparture,
                plannedArrival = dto.schedule.plannedArrival,
                daysOfOperations = mutableSetOf(DayOfWeek.MONDAY)
            )
        )
        whenever(flightRepository.save(any<Flight>())).thenReturn(savedFlight)

        val result = flightService.createFlight(dto)

        assertNotNull(result)
        assertEquals(dto.flightNumber, result.flightNumber)
        verify(flightRepository).save(any<Flight>())
    }

    @Test
    fun `createFlight should throw error when departure and arrival are the same`() {
        val dto = createValidFlightDTO().copy(
            departureAirportCode = "OPO",
            arrivalAirportCode = "OPO"
        )

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("Departure and arrival airports cannot be the same", exception.message)
    }

    @Test
    fun `createFlight should throw error when no days of operation provided`() {
        val invalidSchedule = FlightScheduleDTO(
            plannedDeparture = LocalTime.of(10, 0),
            plannedArrival = LocalTime.of(12, 0),
            daysOfOperations = emptySet()
        )
        val dto = createValidFlightDTO().copy(schedule = invalidSchedule)

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("At least one day of operation is required", exception.message)
    }

    @Test
    fun `createFlight should throw error when airline client verification fails (aircraft type)`() {
        val dto = createValidFlightDTO()
        whenever(airlineClient.verifyAircraftType(
            any(), any())).thenReturn(false)

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("Invalid airline or aircraft type", exception.message)
    }

    @Test
    fun `createFlight should throw error when flight number already exists`() {
        val dto = createValidFlightDTO()
        whenever(airlineClient.verifyAircraftType(
            any(), any())).thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            dto.airlineIataCode, dto.flightNumber)).thenReturn(true)

        val exception = assertThrows<DuplicateFlightNumberException> {
            flightService.createFlight(dto)
        }
        assertEquals(
            "Flight number ${dto.flightNumber} already exists for airline ${dto.airlineIataCode}",
            exception.message
        )
    }

    @Test
    fun `createFlight should throw error when intermediate stop is same as origin`() {
        val dto = createValidFlightDTO().copy(
            intermediateStops = listOf(IntermediateStopDTO("LIS", 1)) // LIS is origin
        )
        val depAirport = Airport("LIS", "Lisbon", "Lisbon", "Portugal")
        val arrAirport = Airport("OPO", "Porto", "Porto", "Portugal")

        whenever(airportRepository.findById("LIS")).thenReturn(
            Optional.of(depAirport)
        )
        whenever(airportRepository.findById("OPO")).thenReturn(
            Optional.of(arrAirport)
        )
        whenever(airlineClient.verifyAircraftType(
            any(), any()))
            .thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            any(), any()))
            .thenReturn(false)

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("Stop cannot be origin or destination", exception.message)
    }

    @Test
    fun `getAllFlights should call repository with correct day of week`() {
        val date = LocalDate.of(2026, 5, 4) // monday
        whenever(flightRepository.searchByRouteAndDepartureDate(
            any(), any(), eq(DayOfWeek.MONDAY)))
            .thenReturn(emptyList())

        flightService.getAllFlights("LIS", "OPO", date)

        verify(flightRepository)
            .searchByRouteAndDepartureDate("LIS", "OPO", DayOfWeek.MONDAY)
    }

    @Test
    fun `getFlightById should return flight when exists`() {
        val id = UUID.randomUUID()
        val flight = createSampleFlight(id)
        whenever(flightRepository.findById(id))
            .thenReturn(Optional.of(flight))

        val result = flightService.getFlightById(id)

        assertNotNull(result)
        assertEquals("TP123", result.flightNumber)
    }

    @Test
    fun `getFlightById should throw error when not found`() {
        val id = UUID.randomUUID()
        whenever(flightRepository.findById(id)).thenReturn(Optional.empty())

        assertThrows<NoSuchElementException> {
            flightService.getFlightById(id)
        }
    }

    @Test
    fun `getAllAirports should return list`() {
        whenever(airportRepository.findAll())
            .thenReturn(
                listOf(Airport("LIS", "Lisbon", "Lisbon", "Portugal"))
            )

        val result = flightService.getAllAirports()

        assertEquals(1, result.size)
        assertEquals("LIS", result[0].code)
    }

    @Test
    fun `getAllAmenities should return list`() {
        whenever(amenityRepository.findAll())
            .thenReturn(listOf(
                Amenity(UUID.randomUUID(), "WiFi", "Internet")
            ))

        val result = flightService.getAllAmenities()

        assertEquals(1, result.size)
        assertEquals("WiFi", result[0].name)
    }

    @Test
    fun `updateFlightStatus should update and save`() {
        val id = UUID.randomUUID()
        val flight = createSampleFlight(id)
        whenever(flightRepository.findById(id)).thenReturn(Optional.of(flight))
        whenever(flightRepository.save(any<Flight>())).thenAnswer { it.arguments[0] as Flight }

        val result = flightService.updateFlightStatus(id, FlightStatus.DEPARTED)

        assertEquals(FlightStatus.DEPARTED, result.status)
        verify(flightRepository).save(any<Flight>())
    }

    @Test
    fun `fetchAirport should throw error when not found`() {
        val dto = createValidFlightDTO().copy(departureAirportCode = "UNKNOWN")

        whenever(airlineClient.verifyAircraftType(
            any(), any()))
            .thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            any(), any()))
            .thenReturn(false)
        whenever(airportRepository.findById("UNKNOWN"))
            .thenReturn(Optional.empty())
        
        assertThrows<NoSuchElementException> {
            flightService.createFlight(dto)
        }
    }

    @Test
    fun `fetchAmenities should throw error when some not found`() {
        val amenityId = UUID.randomUUID()
        val dto = createValidFlightDTO().copy(amenityIds = setOf(amenityId))
        
        whenever(airportRepository.findById(any()))
            .thenReturn(
                Optional.of(
                    Airport("LIS", "", "", "")
                )
            )
        whenever(airlineClient.verifyAircraftType(any(), any()))
            .thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            any(), any()))
            .thenReturn(false)
        whenever(amenityRepository.findAllById(setOf(amenityId)))
            .thenReturn(emptyList()) // Found 0, expected 1

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("One or more amenities were not found", exception.message)
    }

    @Test
    fun `mapIntermediateStops should throw error when order is invalid`() {
        val dto = createValidFlightDTO().copy(
            intermediateStops = listOf(IntermediateStopDTO("MAD", 0)) // order must be > 0
        )

        whenever(airportRepository.findById(any()))
            .thenReturn(Optional.of(
                Airport("LIS", "", "", "")
            ))
        whenever(airlineClient.verifyAircraftType(any(), any()))
            .thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            any(), any()))
            .thenReturn(false)

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("Stop order must be > 0", exception.message)
    }

    @Test
    fun `mapIntermediateStops should throw error when orders are not unique`() {
        val dto = createValidFlightDTO().copy(
            intermediateStops = listOf(
                IntermediateStopDTO("MAD", 1),
                IntermediateStopDTO("BCN", 1)
            )
        )

        whenever(airportRepository.findById(any()))
            .thenReturn(Optional.of(
                Airport("LIS", "", "", ""))
            )
        whenever(airlineClient.verifyAircraftType(any(), any()))
            .thenReturn(true)
        whenever(flightRepository.existsByAirlineIataCodeAndFlightNumber(
            any(), any()))
            .thenReturn(false)

        val exception = assertThrows<IllegalArgumentException> {
            flightService.createFlight(dto)
        }
        assertEquals("Stop orders must be unique", exception.message)
    }

    private fun createValidFlightDTO() = FlightDTO(
        flightNumber = "TP123",
        airlineIataCode = "TP",
        aircraftTypeId = UUID.randomUUID(),
        departureAirportCode = "LIS",
        arrivalAirportCode = "OPO",
        status = FlightStatus.SCHEDULED,
        schedule = FlightScheduleDTO(
            plannedDeparture = LocalTime.of(10, 0),
            plannedArrival = LocalTime.of(11, 0),
            daysOfOperations = setOf(DayOfWeek.MONDAY)
        ),
        amenityIds = emptySet(),
        intermediateStops = emptyList()
    )

    private fun createSampleFlight(id: UUID) = Flight(
        id = id,
        flightNumber = "TP123",
        airlineIataCode = "TP",
        aircraftTypeId = UUID.randomUUID(),
        status = FlightStatus.SCHEDULED,
        departureAirport = Airport("LIS", "Lisbon", "Lisbon", "Portugal"),
        arrivalAirport = Airport("OPO", "Porto", "Porto", "Portugal"),
        schedule = FlightSchedule(
            id = UUID.randomUUID(),
            plannedDeparture = LocalTime.now(),
            plannedArrival = LocalTime.now(),
            daysOfOperations = mutableSetOf(DayOfWeek.MONDAY)
        )
    )
}
