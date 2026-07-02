package pt.unl.fct.iadi.airportmanagement.flight.controller

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AirportDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AmenityDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightScheduleDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.exception.DuplicateFlightNumberException
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import pt.unl.fct.iadi.airportmanagement.flight.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.flight.security.JwtService
import pt.unl.fct.iadi.airportmanagement.flight.service.FlightService
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

@WebMvcTest(FlightController::class)
@WithMockUser(roles = ["AIRLINE_REPRESENTATIVE"])
class TestFlightController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var flightService: FlightService
    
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
    fun `POST createFlight should return 201 and the created flight`() {
        val flightDTO = createSampleDTO()

        whenever(
            flightService.createFlight(any()))
            .thenReturn(flightDTO)

        mockMvc.perform(post("/flights")
            .with(csrf()) // Satisfy CSRF if enabled
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(flightDTO)))
            .andExpect(status().isCreated)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.flightNumber").value("TP123"))
    }

    @Test
    fun `POST createFlight should return 403 when service throws IllegalAccessException`() {
        val dto = createSampleDTO()

        whenever(flightService
            .createFlight(any()))
            .thenAnswer { throw IllegalAccessException("Access denied") }

        mockMvc.perform(post("/flights")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isForbidden) // Expect 403
            .andExpect(jsonPath("$.error").value("FORBIDDEN"))
    }

    @Test
    @WithMockUser(roles = ["PASSENGER"])
    fun `GET getAllFlights should return 200 and a list of flights`() {
        val flights = listOf(createSampleDTO())

        whenever(
            flightService.getAllFlights(
                any(), any(), any())
        ).thenReturn(flights)

        mockMvc.perform(get("/flights")
            .param("origin", "LIS")
            .param("destination", "OPO")
            .param("travelDate", "2026-05-03"))
            .andExpect(status().isOk)
            .andExpect(
                content()
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].flightNumber").value("TP123"))
    }

    @Test
    @WithMockUser(roles = ["AIRLINE_REPRESENTATIVE"])
    fun `GET getAllFlights should allow AIRLINE_REPRESENTATIVE to search flights`() {
        val flights = listOf(createSampleDTO())

        whenever(
            flightService.getAllFlights(
                any(), any(), any())
        ).thenReturn(flights)

        mockMvc.perform(get("/flights")
            .param("origin", "LIS")
            .param("destination", "OPO")
            .param("travelDate", "2026-05-03"))
            .andExpect(status().isOk)
    }

    @Test
    @WithMockUser(roles = ["PASSENGER"])
    fun `GET getFlightById should return 200 and the flight when it exists`() {
        val id = UUID.randomUUID()
        val flightDTO = createSampleDTO()

        whenever(
            flightService.getFlightById(id))
            .thenReturn(flightDTO)

        mockMvc.perform(get("/flights/{id}", id))
            .andExpect(status().isOk)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.flightNumber").value("TP123"))
    }

    @Test
    fun `GET getFlightById should return 200 with empty body when flight does not exist`() {
        val id = UUID.randomUUID()

        whenever(flightService.getFlightById(id)).thenReturn(null)

        mockMvc.perform(get("/flights/$id"))
            .andExpect(status().isOk)
            .andExpect(content().string(""))
    }

    @Test
    fun `GET getAllAirports should return 200`() {
        whenever(flightService.getAllAirports())
            .thenReturn(
                listOf(AirportDTO("LIS", "Lisbon", "Lisbon", "Portugal"))
            )

        mockMvc.perform(get("/flights/airports"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].code").value("LIS"))
    }

    @Test
    fun `GET getAllAmenities should return 200`() {
        whenever(flightService.getAllAmenities())
            .thenReturn(
                listOf(AmenityDTO(UUID.randomUUID(), "WiFi", "Internet"))
            )

        mockMvc.perform(get("/flights/amenities"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].name").value("WiFi"))
    }

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `PATCH updateFlightStatus should return 200`() {
        val id = UUID.randomUUID()
        val response = createSampleDTO().copy(status = FlightStatus.DEPARTED)
        whenever(flightService.updateFlightStatus(id, FlightStatus.DEPARTED))
            .thenReturn(response)

        mockMvc.perform(patch("/flights/{id}", id)
            .with(csrf())
            .param("status", "DEPARTED"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("DEPARTED"))
    }

    @Test
    fun `POST createFlight with invalid data should return 400`() {
        val invalidDto = createSampleDTO().copy(flightNumber = "")

        mockMvc.perform(post("/flights")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidDto)))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("VALIDATION"))
    }

    @Test
    fun `GET getFlightById when missing should return 404`() {
        val id = UUID.randomUUID()
        whenever(flightService.getFlightById(id))
            .thenThrow(NoSuchElementException("Flight not found"))

        mockMvc.perform(get("/flights/{id}", id))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("NOT_FOUND"))
    }

    @Test
    fun `POST createFlight with duplicate flight number should return 409`() {
        val dto = createSampleDTO()
        whenever(flightService.createFlight(any()))
            .thenThrow(DuplicateFlightNumberException("Duplicate"))

        mockMvc.perform(post("/flights")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("CONFLICT"))
    }

    @Test
    fun `GET getAllAirports with illegal state should return 500`() {
        whenever(flightService.getAllAirports())
            .thenThrow(IllegalStateException("Error"))

        mockMvc.perform(get("/flights/airports"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
    }

    @Test
    fun `GET getAllAirports with illegal argument should return 400`() {
        whenever(flightService.getAllAirports())
            .thenThrow(IllegalArgumentException("Error"))

        mockMvc.perform(get("/flights/airports"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
    }

    private fun createSampleDTO() = FlightDTO(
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
}
