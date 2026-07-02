package pt.unl.fct.iadi.airportmanagement.booking.service

import feign.FeignException
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.mock
import org.mockito.kotlin.*
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import pt.unl.fct.iadi.airportmanagement.booking.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.booking.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.booking.client.PassengerClient
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.FlightStatus
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.CreateBookingRequest
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.model.TravelClass
import pt.unl.fct.iadi.airportmanagement.booking.repository.BookingRepository
import pt.unl.fct.iadi.airportmanagement.booking.security.BookingPrincipal
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.PassengerDTO
import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingTicket
import java.util.Optional

class TestBookingService {

    private var bookingRepository = mock(BookingRepository::class.java)
    private var flightClient = mock(FlightClient::class.java)
    private var passengerClient = mock(PassengerClient::class.java)
    private var journeyClient = mock(JourneyClient::class.java)

    private lateinit var bookingService: BookingService

    private val currentPassengerId = UUID.randomUUID()
    private val currentUsername = "testUser"

    @BeforeEach
    fun setup() {
        bookingService = BookingService(
            bookingRepository,
            flightClient,
            passengerClient,
            journeyClient,
        )

        setMockAuthentication(currentUsername, currentPassengerId, listOf("ROLE_USER"))
    }

    @Test
    fun `createBooking should succeed with valid data`() {
        val flightId = UUID.randomUUID()

        val request = CreateBookingRequest(
            flightId,
            LocalDate.now(),
            emptySet(),
            TravelClass.ECONOMY,
            BigDecimal.TEN
        )

        whenever(flightClient.getFlightById(flightId))
            .thenReturn(FlightDTO(flightId, FlightStatus.SCHEDULED))

        whenever(passengerClient.getPassengerById(any()))
            .thenReturn(PassengerDTO(currentPassengerId))
        
        whenever(bookingRepository.save(any<Booking>())).thenAnswer {
            val booking = it.arguments[0] as Booking
            if (booking.id == null) booking.id = UUID.randomUUID()
            booking
        }

        val result = bookingService.createBooking(request)

        assertNotNull(result)
        assertEquals(flightId, result.flightId)
        assertEquals(currentPassengerId, result.createdByPassengerId)
    }

    @Test
    fun `createBooking should throw exception if flight not found`() {
        val flightId = UUID.randomUUID()
        val request = CreateBookingRequest(
            flightId,
            LocalDate.now(),
            emptySet(),
            TravelClass.ECONOMY,
            BigDecimal.TEN)

        whenever(flightClient.getFlightById(flightId))
            .thenThrow(FeignException.NotFound::class.java)

        assertThrows<NoSuchElementException> {
            bookingService.createBooking(request)
        }
    }

    @Test
    fun `getBookings for admin should call searchBookings`() {
        setMockAuthentication("admin", currentPassengerId, listOf("ROLE_AIRPORT_ADMIN"))

        whenever(bookingRepository.searchBookings(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull()))
            .thenReturn(emptyList())

        bookingService.getBookings(null, null, null, null, null)

        verify(bookingRepository).searchBookings(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())
    }

    @Test
    fun `getBookings for regular user should filter results`() {
        setMockAuthentication(currentUsername, currentPassengerId, listOf("ROLE_USER"))

        val flightId = UUID.randomUUID()
        val booking = Booking(
            flightId = flightId,
            travelDate = LocalDate.now(),
            createdByUsername = "test",
            createdByPassengerId = currentPassengerId
        )

        whenever(bookingRepository.findAssociatedWithPassenger(currentPassengerId))
            .thenReturn(listOf(booking))

        val results = bookingService.getBookings(UUID.randomUUID(), null, null, null, null)
        assertEquals(0, results.size)
    }

    @Test
    fun `assignSeat should change status to CHECKED_IN when all seats assigned`() {
        val bookingId = UUID.randomUUID()
        val ticketId = UUID.randomUUID()

        val booking = Booking(
            id = bookingId,
            flightId = UUID.randomUUID(),
            createdByUsername = currentUsername,
            createdByPassengerId = currentPassengerId,
            travelDate = LocalDate.now(),
            status = BookingStatus.CONFIRMED
        )

        val ticket = BookingTicket(
            id = ticketId,
            booking = booking,
            passengerId = currentPassengerId,
            travelClass = TravelClass.ECONOMY,
            pricePaid = BigDecimal.TEN
        )
        booking.tickets.add(ticket)

        whenever(bookingRepository.findById(bookingId))
            .thenReturn(Optional.of(booking))
        whenever(bookingRepository.countSeatTakenOnFlightExcludingTicket(any(), any(), any())).thenReturn(0L)
        whenever(bookingRepository.save(any<Booking>())).thenAnswer { it.arguments[0] as Booking }

        val result = bookingService.assignSeat(bookingId, ticketId, "12A")

        assertEquals(BookingStatus.CHECKED_IN, result.status)
    }

    @Test
    fun `assignSeat should throw error if seat is taken`() {
        val bookingId = UUID.randomUUID()
        val ticketId = UUID.randomUUID()

        val booking = Booking(
            id = bookingId,
            flightId = UUID.randomUUID(),
            createdByUsername = currentUsername,
            createdByPassengerId = currentPassengerId,
            travelDate = LocalDate.now(),
            status = BookingStatus.CONFIRMED
        )
        booking.tickets.add(BookingTicket(id = ticketId, booking = booking, passengerId = currentPassengerId, travelClass = TravelClass.ECONOMY, pricePaid = BigDecimal.TEN))

        whenever(bookingRepository.findById(bookingId)).thenReturn(Optional.of(booking))
        whenever(bookingRepository.countSeatTakenOnFlightExcludingTicket(any(), any(), any())).thenReturn(1L)

        assertThrows<IllegalArgumentException> {
            bookingService.assignSeat(bookingId, ticketId, "12A")
        }
    }

    @Test
    fun `cancelBooking should throw exception if user is not the creator`() {
        val id = UUID.randomUUID()
        val booking = Booking(
            id = id,
            flightId = UUID.randomUUID(),
            createdByUsername = "otherUser",
            createdByPassengerId = UUID.randomUUID(),
            travelDate = LocalDate.now(),
            status = BookingStatus.CONFIRMED
        )

        whenever(bookingRepository.findById(id)).thenReturn(Optional.of(booking))

        assertThrows<IllegalAccessException> {
            bookingService.cancelBooking(id)
        }
    }

    @Test
    fun `createBooking should throw exception if flight is cancelled`() {
        val flightId = UUID.randomUUID()
        val request = CreateBookingRequest(flightId, LocalDate.now(), emptySet(), TravelClass.ECONOMY, BigDecimal.TEN)

        whenever(flightClient.getFlightById(flightId)).thenReturn(FlightDTO(flightId, FlightStatus.CANCELLED))

        assertThrows<IllegalArgumentException> {
            bookingService.createBooking(request)
        }
    }

    @Test
    fun `getBookings should resolve passengerId from email`() {
        setMockAuthentication("admin", currentPassengerId, listOf("ROLE_AIRPORT_ADMIN"))

        val email = "test@example.com"
        val resolvedId = UUID.randomUUID()

        whenever(passengerClient.searchPassengers(null, email)).thenReturn(listOf(PassengerDTO(resolvedId)))
        whenever(bookingRepository.searchBookings(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())).thenReturn(emptyList())

        bookingService.getBookings(null, null, email, null, null)

        verify(bookingRepository).searchBookings(eq(null), eq(resolvedId), eq(null), eq(null))
    }

    private fun setMockAuthentication(username: String, passengerId: UUID?, roles: List<String>) {
        val authorities = roles.map { SimpleGrantedAuthority(it) }
        val principal = BookingPrincipal(
            username = username,
            passengerId = passengerId,
            airlineIataCode = "TP",
            roles = roles
        )
        val auth = UsernamePasswordAuthenticationToken(principal, null, authorities)
        SecurityContextHolder.getContext().authentication = auth
    }
}
