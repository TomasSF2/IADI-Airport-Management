package pt.unl.fct.iadi.airportmanagement.booking.controller

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.*
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.model.TravelClass
import pt.unl.fct.iadi.airportmanagement.booking.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.booking.security.JwtService
import pt.unl.fct.iadi.airportmanagement.booking.service.BookingService
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@WebMvcTest(BookingController::class)
@WithMockUser(roles = ["PASSENGER"])
class TestBookingController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var bookingService: BookingService

    @MockitoBean
    private lateinit var jwtService: JwtService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        whenever(jwtFilter.doFilter(any(), any(), any())).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(args[0] as ServletRequest, args[1] as ServletResponse)
        }
    }

    @Test
    fun `GET getBookings should return 200 and list of bookings`() {
        val booking = createSampleDTO()
        whenever(bookingService
            .getBookings(
                anyOrNull(),
                anyOrNull(),
                anyOrNull(),
                anyOrNull(),
                anyOrNull()
            )
        ).thenReturn(listOf(booking))

        mockMvc.perform(get("/bookings"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(booking.id.toString()))
    }

    @Test
    fun `GET getBookingById should return 200 and booking`() {
        val id = UUID.randomUUID()
        val booking = createSampleDTO().copy(id = id)
        whenever(bookingService.getBookingById(id))
            .thenReturn(booking)

        mockMvc.perform(get("/bookings/{id}", id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id")
                .value(id.toString()))
    }

    @Test
    fun `POST createBooking should return 201 and created booking`() {
        val request = CreateBookingRequest(
            UUID.randomUUID(),
            LocalDate.now(),
            emptySet(),
            TravelClass.ECONOMY,
            BigDecimal.TEN)
        val response = createSampleDTO()
        whenever(bookingService
            .createBooking(any())).thenReturn(response)

        mockMvc.perform(post("/bookings")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated)
            .andExpect(
                jsonPath("$.id")
                    .value(response.id.toString()))
    }

    @Test
    fun `DELETE deleteBooking should return 200`() {
        val id = UUID.randomUUID()
        val response = createSampleDTO()
        whenever(bookingService.cancelBooking(id)).thenReturn(response)

        mockMvc.perform(delete("/bookings/{id}", id)
            .with(csrf()))
            .andExpect(status().isOk)
    }

    @Test
    fun `GET getBookings with parameters should return 200`() {
        val flightId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val booking = createSampleDTO()
        whenever(bookingService
            .getBookings(
                flightId,
                passengerId,
                "test@example.com",
                BookingStatus.CONFIRMED,
                LocalDate.now()
            )
        ).thenReturn(listOf(booking))

        mockMvc.perform(get("/bookings")
            .param("flightId", flightId.toString())
            .param("passengerId", passengerId.toString())
            .param("passengerEmail", "test@example.com")
            .param("status", "CONFIRMED")
            .param("travelDate", LocalDate.now().toString()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(booking.id.toString()))
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `PATCH assignSeat should return 200`() {
        val bookingId = UUID.randomUUID()
        val ticketId = UUID.randomUUID()
        val request = AssignSeatRequest("12A")
        val response = createSampleDTO()
        
        whenever(bookingService.assignSeat(bookingId, ticketId, "12A"))
            .thenReturn(response)

        mockMvc.perform(patch("/bookings/{bookingId}/tickets/{ticketId}", bookingId, ticketId)
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(response.id.toString()))
    }

    @Test
    fun `POST createBooking with invalid data should return 400`() {
        val request = CreateBookingRequest(
            UUID.randomUUID(),
            LocalDate.now(),
            emptySet(),
            TravelClass.ECONOMY,
            BigDecimal("-10.00")) // Assuming price must be positive, let's check validation

        mockMvc.perform(post("/bookings")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION"))
    }

    @Test
    fun `GET getBookingById not found should return 404`() {
        val id = UUID.randomUUID()
        whenever(bookingService.getBookingById(id))
            .thenThrow(NoSuchElementException("Booking not found"))

        mockMvc.perform(get("/bookings/{id}", id))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("NOT_FOUND"))
    }

    @Test
    fun `DELETE deleteBooking with illegal access should return 403`() {
        val id = UUID.randomUUID()
        // Use doAnswer to bypass Mockito's checked exception validation for Kotlin
        org.mockito.kotlin.doAnswer { throw IllegalAccessException("Access denied") }
            .whenever(bookingService).cancelBooking(id)

        mockMvc.perform(delete("/bookings/{id}", id)
            .with(csrf()))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.error").value("FORBIDDEN"))
    }

    @Test
    fun `GET getBookings with illegal argument should return 400`() {
        whenever(bookingService.getBookings(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull()))
            .thenThrow(IllegalArgumentException("Bad request"))

        mockMvc.perform(get("/bookings"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
    }

    @Test
    fun `GET getBookings with illegal state should return 500`() {
        whenever(bookingService.getBookings(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull()))
            .thenThrow(IllegalStateException("Internal error"))

        mockMvc.perform(get("/bookings"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
    }

    private fun createSampleDTO() = BookingDTO(
        id = UUID.randomUUID(),
        flightId = UUID.randomUUID(),
        travelDate = LocalDate.now(),
        createdByUsername = "passenger",
        createdByPassengerId = UUID.randomUUID(),
        status = BookingStatus.CONFIRMED,
        createdAt = LocalDateTime.now(),
        passengerIds = emptySet(),
        tickets = emptyList()
    )
}
