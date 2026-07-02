package pt.unl.fct.iadi.airportmanagement.journey.service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import pt.unl.fct.iadi.airportmanagement.journey.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.journey.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.journey.client.dto.*
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.CreateJourneyRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.exception.DuplicateJourneyException
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import pt.unl.fct.iadi.airportmanagement.journey.repository.JourneyRepository
import pt.unl.fct.iadi.airportmanagement.journey.security.CustomAuthenticationDetails
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class TestJourneyService {

    private val journeyRepository = mock<JourneyRepository>()
    private val bookingClient = mock<BookingClient>()
    private val flightClient = mock<FlightClient>()

    private lateinit var journeyService: JourneyService

    private val passengerId = UUID.randomUUID()
    private val flightId = UUID.randomUUID()

    @BeforeEach
    fun setup() {
        journeyService = JourneyService(journeyRepository, bookingClient, flightClient)
        setMockAuthentication(passengerId)
    }

    @AfterEach
    fun teardown() {
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `getMyJourneys should return list of journey DTOs enriched with flight data`() {
        val journey = makeJourney()
        whenever(journeyRepository.findByPassengerIdOrderByTravelDateDescCreatedAtDesc(passengerId))
            .thenReturn(listOf(journey))
        whenever(flightClient.getFlightById(flightId)).thenReturn(makeFlightDTO())

        val result = journeyService.getMyJourneys()

        assertEquals(1, result.size)
        assertEquals(JourneyStatus.BOOKED, result[0].status)
        assertEquals("TP101", result[0].flightNumber)
    }

    @Test
    fun `getMyJourneys should return empty list when no journeys`() {
        whenever(journeyRepository.findByPassengerIdOrderByTravelDateDescCreatedAtDesc(passengerId))
            .thenReturn(emptyList())

        val result = journeyService.getMyJourneys()

        assertEquals(0, result.size)
    }

    @Test
    fun `getMyJourneys should throw IllegalAccessException when not authenticated`() {
        SecurityContextHolder.clearContext()

        assertThrows<IllegalAccessException> {
            journeyService.getMyJourneys()
        }
    }

    @Test
    fun `getMyJourneys should throw IllegalAccessException when authentication details are not CustomAuthenticationDetails`() {
        val auth = UsernamePasswordAuthenticationToken("user", null, emptyList())
        SecurityContextHolder.getContext().authentication = auth

        assertThrows<IllegalAccessException> {
            journeyService.getMyJourneys()
        }
    }

    @Test
    fun `getMyJourneys should throw IllegalAccessException when passengerId is null`() {
        val auth = UsernamePasswordAuthenticationToken("user", null, emptyList())
        auth.details = CustomAuthenticationDetails(null, null)
        SecurityContextHolder.getContext().authentication = auth

        assertThrows<IllegalAccessException> {
            journeyService.getMyJourneys()
        }
    }

    @Test
    fun `getJourneyById should return journey DTO enriched with flight data`() {
        val id = UUID.randomUUID()
        val journey = makeJourney(id = id)
        whenever(journeyRepository.findJourneyById(id)).thenReturn(journey)
        whenever(flightClient.getFlightById(flightId)).thenReturn(makeFlightDTO())

        val result = journeyService.getJourneyById(id)

        assertNotNull(result)
        assertEquals(id, result.id)
        assertEquals("TP101", result.flightNumber)
    }

    @Test
    fun `createJourney should create journey with BOOKED status and initial history entry`() {
        val bookingId = UUID.randomUUID()
        val request = CreateJourneyRequest(
            bookingId = bookingId,
            passengerId = passengerId,
            flightId = flightId,
            travelDate = LocalDate.now()
        )
        whenever(journeyRepository.existsJourneyByBookingIdAndPassengerId(bookingId, passengerId))
            .thenReturn(false)
        whenever(journeyRepository.save(any<Journey>())).thenAnswer { it.arguments[0] as Journey }

        val result = journeyService.createJourney(request)

        assertNotNull(result)
        assertEquals(JourneyStatus.BOOKED, result.status)
        assertEquals(1, result.history.size)
        assertEquals(JourneyStatus.BOOKED, result.history[0].stateReached)
        verify(journeyRepository).save(any<Journey>())
    }

    @Test
    fun `createJourney should throw DuplicateJourneyException when journey already exists`() {
        val bookingId = UUID.randomUUID()
        val request = CreateJourneyRequest(
            bookingId = bookingId,
            passengerId = passengerId,
            flightId = flightId,
            travelDate = LocalDate.now()
        )
        whenever(journeyRepository.existsJourneyByBookingIdAndPassengerId(bookingId, passengerId))
            .thenReturn(true)

        assertThrows<DuplicateJourneyException> {
            journeyService.createJourney(request)
        }
        verify(journeyRepository, never()).save(any<Journey>())
    }

    @Test
    fun `updateJourneysByFlightStatus should update all active journeys for a flight`() {
        val journey1 = makeJourney(status = JourneyStatus.BOOKED)
        val journey2 = makeJourney(status = JourneyStatus.CHECKED_IN)
        whenever(journeyRepository.findJourneysByFlightId(flightId))
            .thenReturn(mutableListOf(journey1, journey2))

        journeyService.updateJourneysByFlightStatus(flightId, JourneyStatus.CANCELLED)

        assertEquals(JourneyStatus.CANCELLED, journey1.status)
        assertEquals(JourneyStatus.CANCELLED, journey2.status)
    }

    @Test
    fun `updateJourneysByFlightStatus should skip journeys already in COMPLETED status`() {
        val completedJourney = makeJourney(status = JourneyStatus.COMPLETED)
        whenever(journeyRepository.findJourneysByFlightId(flightId))
            .thenReturn(mutableListOf(completedJourney))

        journeyService.updateJourneysByFlightStatus(flightId, JourneyStatus.CANCELLED)

        assertEquals(JourneyStatus.COMPLETED, completedJourney.status)
    }

    @Test
    fun `updateJourneysByFlightStatus should skip journeys already in CANCELLED status`() {
        val cancelledJourney = makeJourney(status = JourneyStatus.CANCELLED)
        whenever(journeyRepository.findJourneysByFlightId(flightId))
            .thenReturn(mutableListOf(cancelledJourney))

        journeyService.updateJourneysByFlightStatus(flightId, JourneyStatus.IN_FLIGHT)

        assertEquals(JourneyStatus.CANCELLED, cancelledJourney.status)
    }

    @Test
    fun `updateJourneysByFlightStatus should skip no-op status changes`() {
        val journey = makeJourney(status = JourneyStatus.BOOKED)
        whenever(journeyRepository.findJourneysByFlightId(flightId))
            .thenReturn(mutableListOf(journey))

        journeyService.updateJourneysByFlightStatus(flightId, JourneyStatus.BOOKED)

        assertEquals(JourneyStatus.BOOKED, journey.status)
        assertEquals(0, journey.history.size)
    }

    @Test
    fun `updateJourneysByFlightStatus should add history entry on status change`() {
        val journey = makeJourney(status = JourneyStatus.BOOKED)
        whenever(journeyRepository.findJourneysByFlightId(flightId))
            .thenReturn(mutableListOf(journey))

        journeyService.updateJourneysByFlightStatus(flightId, JourneyStatus.CHECKED_IN)

        assertEquals(1, journey.history.size)
        assertEquals(JourneyStatus.CHECKED_IN, journey.history[0].stateReached)
    }

    @Test
    fun `updateJourneyByBookingAndPassenger should update journey status and return DTO`() {
        val bookingId = UUID.randomUUID()
        val journey = makeJourney(status = JourneyStatus.BOOKED)
        whenever(journeyRepository.findJourneyByBookingIdAndPassengerId(bookingId, passengerId))
            .thenReturn(journey)

        val result = journeyService.updateJourneyByBookingAndPassenger(
            bookingId, passengerId, JourneyStatus.CHECKED_IN
        )

        assertEquals(JourneyStatus.CHECKED_IN, journey.status)
        assertNotNull(result)
        assertEquals(JourneyStatus.CHECKED_IN, result.status)
    }

    @Test
    fun `updateJourneysByBooking should update all journeys for a booking`() {
        val bookingId = UUID.randomUUID()
        val journey1 = makeJourney(status = JourneyStatus.BOOKED)
        val journey2 = makeJourney(status = JourneyStatus.CHECKED_IN)
        whenever(journeyRepository.findJourneysByBookingId(bookingId))
            .thenReturn(mutableListOf(journey1, journey2))

        journeyService.updateJourneysByBooking(bookingId, JourneyStatus.CANCELLED)

        assertEquals(JourneyStatus.CANCELLED, journey1.status)
        assertEquals(JourneyStatus.CANCELLED, journey2.status)
    }

    @Test
    fun `updateJourneysByBooking should not update completed journeys`() {
        val bookingId = UUID.randomUUID()
        val completedJourney = makeJourney(status = JourneyStatus.COMPLETED)
        whenever(journeyRepository.findJourneysByBookingId(bookingId))
            .thenReturn(mutableListOf(completedJourney))

        journeyService.updateJourneysByBooking(bookingId, JourneyStatus.CANCELLED)

        assertEquals(JourneyStatus.COMPLETED, completedJourney.status)
    }

    private fun setMockAuthentication(passengerId: UUID) {
        val auth = UsernamePasswordAuthenticationToken(
            "passenger", null, listOf(SimpleGrantedAuthority("ROLE_PASSENGER"))
        )
        auth.details = CustomAuthenticationDetails(passengerId, null)
        SecurityContextHolder.getContext().authentication = auth
    }

    private fun makeJourney(
        id: UUID = UUID.randomUUID(),
        status: JourneyStatus = JourneyStatus.BOOKED
    ) = Journey(
        id = id,
        bookingId = UUID.randomUUID(),
        passengerId = passengerId,
        flightId = flightId,
        travelDate = LocalDate.now(),
        status = status,
        createdAt = LocalDateTime.now()
    )

    private fun makeFlightDTO() = FlightDTO(
        id = flightId,
        flightNumber = "TP101",
        airlineIataCode = "TP",
        aircraftTypeId = UUID.randomUUID(),
        departureAirportCode = "LIS",
        arrivalAirportCode = "OPO",
        status = FlightStatus.SCHEDULED,
        schedule = FlightScheduleDTO(
            plannedDeparture = LocalTime.of(8, 0),
            plannedArrival = LocalTime.of(9, 0),
            daysOfOperations = setOf(DayOfWeek.MONDAY)
        )
    )
}
