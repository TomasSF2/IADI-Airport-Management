package pt.unl.fct.iadi.airportmanagement.frontend.controller

import feign.FeignException
import feign.Request
import feign.RequestTemplate
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.UserClient
import java.util.UUID

import org.springframework.security.access.AccessDeniedException

@WebMvcTest(BookingController::class)
class TestGlobalExceptionHandler {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var bookingClient: BookingClient

    @MockitoBean
    private lateinit var userClient: UserClient

    @MockitoBean
    private lateinit var flightClient: FlightClient

    @Test
    @WithMockUser
    fun `handleFeignException 404 should return error view`() {
        val request = Request.create(Request.HttpMethod.GET, "/url", emptyMap(), null, RequestTemplate())
        whenever(bookingClient.getBookingById(any())).thenThrow(FeignException.NotFound("Not Found", request, null, emptyMap()))

        mockMvc.perform(get("/bookings/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound)
            .andExpect(view().name("error"))
            .andExpect(model().attribute("message", "The requested resource could not be found."))
    }

    @Test
    @WithMockUser
    fun `handleGenericException should return error view`() {
        whenever(bookingClient.getBookingById(any())).thenThrow(RuntimeException("Fatal error"))

        mockMvc.perform(get("/bookings/{id}", UUID.randomUUID()))
            .andExpect(status().isInternalServerError)
            .andExpect(view().name("error"))
            .andExpect(model().attribute("message", "A server error occurred. Please try again later."))
    }

    @Test
    @WithMockUser
    fun `handleAccessDeniedException should return error view`() {
        whenever(bookingClient.getBookingById(any()))
            .thenThrow(AccessDeniedException("Forbidden"))

        mockMvc.perform(get("/bookings/{id}", UUID.randomUUID()))
            .andExpect(status().isForbidden)
            .andExpect(view().name("error"))
            .andExpect(model().attribute(
                "message",
                "You do not have permission to access this page.")
            )
    }
}
