package pt.unl.fct.iadi.airportmanagement.user.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.user.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.user.security.JwtService
import pt.unl.fct.iadi.airportmanagement.user.service.PassengerService
import java.util.*
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse

import org.springframework.security.test.context.support.WithMockUser

@WebMvcTest(PassengerController::class)
@WithMockUser(roles = ["AIRPORT_ADMIN"])
class TestGlobalExceptionHandler {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var passengerService: PassengerService

    @MockitoBean
    private lateinit var jwtService: JwtService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @BeforeEach
    fun setup() {
        whenever(jwtFilter.doFilter(
            any(),
            any(),
            any())
        ).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(
                args[0] as ServletRequest, args[1] as ServletResponse
            )
        }
    }

    @Test
    fun `handleIllegalState should return 500`() {
        whenever(passengerService.getAllPassengers())
            .thenThrow(IllegalStateException("Internal error"))

        mockMvc.perform(get("/passengers"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
    }

    @Test
    fun `handleIllegalArgument should return 400`() {
        whenever(passengerService.getAllPassengers())
            .thenThrow(IllegalArgumentException("Bad request"))

        mockMvc.perform(get("/passengers"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
    }

    @Test
    fun `handleIllegalAccess should return 403`() {
        // Use doAnswer to bypass Mockito's checked exception validation for Kotlin
        whenever(passengerService.getAllPassengers())
            .thenAnswer {
                throw IllegalAccessException("Denied")
            }

        mockMvc.perform(get("/passengers"))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.error").value("FORBIDDEN"))
    }

    @Test
    fun `handleNoSuchElement should return 404`() {
        whenever(passengerService.getAllPassengers())
            .thenThrow(NoSuchElementException("Not found"))

        mockMvc.perform(get("/passengers"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("NOT_FOUND"))
    }
}
