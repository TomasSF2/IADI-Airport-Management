package pt.unl.fct.iadi.airportmanagement.airline.controller

import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import pt.unl.fct.iadi.airportmanagement.airline.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.airline.security.JwtService
import pt.unl.fct.iadi.airportmanagement.airline.service.AirlineService
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import pt.unl.fct.iadi.airportmanagement.airline.controller.dto.AircraftTypeDTO
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import java.util.UUID

@WebMvcTest(AirlineController::class)
@WithMockUser(roles = ["AIRLINE_REPRESENTATIVE"])
class TestAirlineController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var airlineService: AirlineService

    @MockitoBean
    private lateinit var jwtService: JwtService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @BeforeEach
    fun setup() {
        whenever(jwtFilter.doFilter(any(), any(), any())).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(args[0] as ServletRequest, args[1] as ServletResponse)
        }
    }

    @Test
    fun `GET verifyAircraftType should return true when aircraft belongs to airline`() {
        val iataCode = "TP"
        val aircraftId = UUID.randomUUID()

        whenever(airlineService
            .verifyAircraftType(iataCode, aircraftId))
            .thenReturn(true)

        mockMvc.perform(get("/airlines/$iataCode/aircraft-types/$aircraftId"))
            .andExpect(status().isOk)
            .andExpect(content().string("true"))
    }

    @Test
    fun `GET verifyAircraftType should return false when aircraft does not belong to airline`() {
        val iata = "TP"
        val aircraftId = UUID.randomUUID()

        whenever(airlineService.verifyAircraftType(iata, aircraftId)).thenReturn(false)

        mockMvc.perform(get("/airlines/$iata/aircraft-types/$aircraftId"))
            .andExpect(status().isOk)
            .andExpect(content().string("false"))
    }

    @Test
    fun `GET getAllAircraftTypes should return list of aircraft types`() {
        val iata = "TP"
        val aircraftTypes = listOf(
            AircraftTypeDTO(
                id = UUID.randomUUID(),
                modelName = "A320",
                airlineIataCode = iata,
            ),
            AircraftTypeDTO(
                id = UUID.randomUUID(),
                modelName = "737-800",
                airlineIataCode = iata,
            )
        )

        whenever(airlineService
            .getAllAircraftTypes(iata))
            .thenReturn(aircraftTypes)

        mockMvc.perform(get("/airlines/$iata/aircraft-types"))
            .andExpect(status().isOk)
            .andExpect(
                jsonPath("$.length()")
                    .value(2))
            .andExpect(jsonPath("$[0].modelName")
                .value("A320"))
            .andExpect(jsonPath("$[1].modelName")
                .value("737-800"))
    }

    @Test
    fun `GET getAllAircraftTypes should return empty list when no types found`() {
        val iata = "TP"
        whenever(airlineService.getAllAircraftTypes(iata))
            .thenReturn(emptyList())

        mockMvc.perform(get("/airlines/$iata/aircraft-types"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
            .andExpect(content().string("[]"))
    }
}