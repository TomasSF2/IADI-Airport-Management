package pt.unl.fct.iadi.airportmanagement.user.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.PassengerDTO
import pt.unl.fct.iadi.airportmanagement.user.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.user.security.JwtService
import pt.unl.fct.iadi.airportmanagement.user.service.PassengerService
import java.util.*
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse

@WebMvcTest(PassengerController::class)
@WithMockUser(roles = ["AIRPORT_ADMIN"])
class TestPassengerController {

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
        )
            .thenAnswer { invocation ->
                val args = invocation.arguments
                (args[2] as FilterChain)
                    .doFilter(
                        args[0] as ServletRequest,
                        args[1] as ServletResponse
                    )
        }
    }

    @Test
    fun `GET getAllPassengers should return list`() {
        whenever(passengerService.getAllPassengers())
            .thenReturn(emptyList())

        mockMvc.perform(get("/passengers"))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
    }

    @Test
    fun `GET searchPassengers should return list`() {
        whenever(passengerService.searchPassengers(anyOrNull(), anyOrNull(), anyOrNull())).thenReturn(emptyList())

        mockMvc.perform(get("/passengers/search").param("email", "test@example.com"))
            .andExpect(status().isOk)
    }

    @Test
    fun `GET getPassengerById should return passenger`() {
        val id = UUID.randomUUID()
        val dto = PassengerDTO(id, "Test", "test@example.com", "test")
        whenever(passengerService.getPassengerById(id))
            .thenReturn(dto)

        mockMvc.perform(get("/passengers/{id}", id))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id.toString()))
    }

    @Test
    fun `GET getPassengerById not found should return 404`() {
        val id = UUID.randomUUID()
        whenever(passengerService.getPassengerById(id))
            .thenThrow(NoSuchElementException("Not found"))

        mockMvc.perform(get("/passengers/{id}", id))
            .andExpect(status().isNotFound)
    }
}
