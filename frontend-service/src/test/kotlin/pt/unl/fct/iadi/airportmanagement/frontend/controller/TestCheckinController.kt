package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.UserClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@WebMvcTest(CheckinController::class)
class TestCheckinController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var bookingClient: BookingClient

    @MockitoBean
    private lateinit var flightClient: FlightClient

    @MockitoBean
    private lateinit var userClient: UserClient

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `GET checkinIndex should redirect to passengers`() {
        mockMvc.perform(get("/checkin"))
            .andExpect(status().is3xxRedirection)
            .andExpect(
                redirectedUrl("/checkin/passengers")
            )
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `GET lookupPassengers should return view`() {
        val passenger = PassengerDTO(
            UUID.randomUUID(),
            "Test",
            "test@example.com"
        )

        whenever(userClient.searchPassengers(email = "test@example.com", name = null))
            .thenReturn(listOf(passenger))

        mockMvc.perform(get(
            "/checkin/passengers"
        ).param("email", "test@example.com"))
            .andExpect(status().isOk)
            .andExpect(view().name("checkin/passengers"))
            .andExpect(model().attributeExists("passengers"))
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `GET lookupBookings should return view`() {
        val flightId = UUID.randomUUID()
        val booking = createSampleBooking(flightId)

        whenever(bookingClient.getBookings(
            eq(flightId),
            anyOrNull(),
            anyOrNull(),
            anyOrNull(),
            anyOrNull())
        ).thenReturn(listOf(booking))

        mockMvc.perform(get(
            "/checkin/bookings"
        ).param("flightId", flightId.toString()))
            .andExpect(status().isOk)
            .andExpect(view().name("checkin/bookings"))
            .andExpect(model().attributeExists("bookings"))
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `GET bookingDetails should return details view with names`() {
        val id = UUID.randomUUID()
        val flightId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val booking = createSampleBooking(flightId).copy(
            id = id,
            tickets = listOf(TicketDTO(
                UUID.randomUUID(),
                passengerId,
                null,
                TravelClass.ECONOMY,
                BigDecimal.ZERO)
            )
        )
        val flight = createSampleFlight(flightId)
        val passenger = PassengerDTO(
            passengerId,
            "John Doe",
            "john@example.com"
        )

        whenever(bookingClient.getBookingById(id))
            .thenReturn(booking)
        whenever(flightClient.getFlightById(flightId))
            .thenReturn(flight)
        whenever(userClient.getPassengerById(passengerId))
            .thenReturn(passenger)

        mockMvc.perform(get("/checkin/bookings/{id}", id))
            .andExpect(status().isOk)
            .andExpect(view().name("checkin/booking-details"))
            .andExpect(model().attributeExists("passengerNames"))
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `POST assignSeat should redirect with success message`() {
        val bookingId = UUID.randomUUID()
        val ticketId = UUID.randomUUID()

        mockMvc.perform(post(
            "/checkin/bookings/{bookingId}/assign-seat", bookingId
        )
            .with(csrf())
            .param("ticketId", ticketId.toString())
            .param("seatNumber", "12A"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/checkin/bookings/$bookingId"))
            .andExpect(flash().attributeExists("successMessage"))

        verify(bookingClient).assignSeat(
            eq(bookingId),
            eq(ticketId),
            any()
        )
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `POST assignSeat should redirect with error message on failure`() {
        val bookingId = UUID.randomUUID()
        val ticketId = UUID.randomUUID()
        
        whenever(bookingClient.assignSeat(
            any(),
            any(),
            any()
        )).thenThrow(RuntimeException("Seat already taken"))

        mockMvc.perform(post(
            "/checkin/bookings/{bookingId}/assign-seat", bookingId
        )
            .with(csrf())
            .param("ticketId", ticketId.toString())
            .param("seatNumber", "12A"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/checkin/bookings/$bookingId"))
            .andExpect(flash().attributeExists("errorMessage"))
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `GET passengerDetails should return view`() {
        val id = UUID.randomUUID()
        val passenger = PassengerDTO(
            id,
            "Test",
            "test@example.com"
        )
        whenever(userClient.getPassengerById(id))
            .thenReturn(passenger)

        mockMvc.perform(get(
            "/checkin/passengers/{id}", id)
        )
            .andExpect(status().isOk)
            .andExpect(view().name("checkin/passenger-details"))
            .andExpect(model().attribute("passenger", passenger))
    }

    private fun createSampleBooking(flightId: UUID) = BookingDTO(
        id = UUID.randomUUID(),
        flightId = flightId,
        travelDate = LocalDate.now(),
        createdByUsername = "user",
        createdByPassengerId = UUID.randomUUID(),
        status = BookingStatus.CONFIRMED,
        createdAt = LocalDateTime.now(),
        passengerIds = emptySet(),
        tickets = emptyList()
    )

    private fun createSampleFlight(id: UUID) = FlightDTO(
        id = id,
        flightNumber = "TP123",
        airlineIataCode = "TP",
        aircraftTypeId = UUID.randomUUID(),
        departureAirportCode = "LIS",
        arrivalAirportCode = "OPO",
        status = "SCHEDULED",
        schedule = FlightScheduleDTO(
            LocalTime.now(),
            LocalTime.now(),
            emptySet())
    )
}
