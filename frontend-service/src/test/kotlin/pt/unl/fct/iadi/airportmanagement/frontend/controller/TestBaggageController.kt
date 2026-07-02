package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.BaggageClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.*
import pt.unl.fct.iadi.airportmanagement.frontend.security.FrontendPrincipal
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@WebMvcTest(BaggageController::class)
class TestBaggageController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var baggageClient: BaggageClient

    @MockitoBean
    private lateinit var bookingClient: BookingClient

    @MockitoBean
    private lateinit var flightClient: FlightClient

    private val passengerId = UUID.randomUUID()
    private val principal = FrontendPrincipal(
        "user",
        listOf("ROLE_PASSENGER"),
        null,
        passengerId
    )
    private val auth = UsernamePasswordAuthenticationToken(
        principal,
        null,
        principal.roles.map {
            SimpleGrantedAuthority(it) }
    )

    @Test
    fun `GET myBaggage should return my baggage view`() {
        val bookingId = UUID.randomUUID()
        val flightId = UUID.randomUUID()
        val claim = BaggageClaimDTO(
            UUID.randomUUID(),
            passengerId,
            bookingId,
            flightId,
            false,
            LocalDateTime.now()
        )
        val booking = createSampleBooking(bookingId, flightId)
        val flight = createSampleFlight(flightId)

        whenever(baggageClient.getClaims()).thenReturn(listOf(claim))
        whenever(bookingClient.getBookings(status = BookingStatus.CHECKED_IN))
            .thenReturn(listOf(booking))
        whenever(bookingClient.getBookingById(any()))
            .thenReturn(booking)
        whenever(flightClient.getFlightById(any()))
            .thenReturn(flight)

        mockMvc.perform(get("/baggage/my").with(
            authentication(auth))
        )
            .andExpect(status().isOk)
            .andExpect(view().name("baggage/my"))
            .andExpect(model().attributeExists("claims"))
            .andExpect(model().attributeExists("checkedInBookings"))
    }

    @Test
    fun `POST openClaim should redirect to my baggage`() {
        val bookingId = UUID.randomUUID()
        val flightId = UUID.randomUUID()

        mockMvc.perform(post("/baggage/claims")
            .with(csrf())
            .with(authentication(auth))
            .param("bookingId", bookingId.toString())
            .param("flightId", flightId.toString()))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/baggage/my"))

        verify(baggageClient).openClaim(any())
    }

    @Test
    fun `POST registerItem should redirect to my baggage`() {
        val claimId = UUID.randomUUID()

        mockMvc.perform(post("/baggage/claims/$claimId/items")
            .with(csrf())
            .with(authentication(auth))
            .param("tagNumber", "TAG123"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/baggage/my"))

        verify(baggageClient).registerItem(eq(claimId), any())
    }

    @Test
    fun `GET baggageManagement should return manage view`() {
        val bookingId = UUID.randomUUID()
        val flightId = UUID.randomUUID()
        val claim = BaggageClaimDTO(
            UUID.randomUUID(),
            passengerId,
            bookingId,
            flightId,
            false,
            LocalDateTime.now()
        )
        val booking = createSampleBooking(bookingId, flightId)
        val flight = createSampleFlight(flightId)

        whenever(baggageClient.getClaims()).thenReturn(listOf(claim))
        whenever(bookingClient.getBookingById(any())).thenReturn(booking)
        whenever(flightClient.getFlightById(any())).thenReturn(flight)

        mockMvc.perform(get("/baggage/manage").with(
            authentication(auth))
        )
            .andExpect(status().isOk)
            .andExpect(view().name("baggage/manage"))
            .andExpect(model().attributeExists("claims"))
    }

    @Test
    fun `POST updateItemStatus should redirect to manage baggage`() {
        val itemId = UUID.randomUUID()

        mockMvc.perform(post("/baggage/items/$itemId/status")
            .with(csrf())
            .with(authentication(auth))
            .param("status", "DROPPED"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/baggage/manage"))

        verify(baggageClient).updateItemStatus(eq(itemId), any())
    }

    private fun createSampleBooking(id: UUID, flightId: UUID) = BookingDTO(
        id = id,
        flightId = flightId,
        passengerIds = setOf(passengerId),
        status = BookingStatus.CHECKED_IN,
        travelDate = java.time.LocalDate.now(),
        createdByUsername = "user",
        createdByPassengerId = passengerId,
        createdAt = LocalDateTime.now(),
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
            emptySet()
        )
    )
}
