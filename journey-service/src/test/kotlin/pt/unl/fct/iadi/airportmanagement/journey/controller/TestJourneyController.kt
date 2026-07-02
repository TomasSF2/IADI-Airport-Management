package pt.unl.fct.iadi.airportmanagement.journey.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.CreateJourneyRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.UpdateJourneyStatusRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.exception.DuplicateJourneyException
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import pt.unl.fct.iadi.airportmanagement.journey.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.journey.service.JourneyService
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@WebMvcTest(JourneyController::class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = ["PASSENGER"])
class TestJourneyController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockitoBean
    private lateinit var journeyService: JourneyService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @Test
    fun `GET journeys should return 200 with list of journeys`() {
        whenever(journeyService.getMyJourneys()).thenReturn(listOf(makeJourneyDTO()))

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].status").value("BOOKED"))
            .andExpect(jsonPath("$[0].flightNumber").value("TP101"))
    }

    @Test
    fun `GET journeys should return 200 with empty list`() {
        whenever(journeyService.getMyJourneys()).thenReturn(emptyList())

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$").isArray)
            .andExpect(jsonPath("$").isEmpty)
    }

    @Test
    fun `GET journey by id should return 200 with journey details`() {
        val id = UUID.randomUUID()
        whenever(journeyService.getJourneyById(id)).thenReturn(makeJourneyDTO(id = id))

        mockMvc.perform(get("/journeys/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("BOOKED"))
    }

    @Test
    fun `GET journey by id should return 404 when not found`() {
        val id = UUID.randomUUID()
        whenever(journeyService.getJourneyById(id)).thenThrow(NoSuchElementException("Not found"))

        mockMvc.perform(get("/journeys/$id"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("NOT_FOUND"))
    }

    @Test
    fun `POST journeys should return 200 when journey is created`() {
        val request = CreateJourneyRequest(
            bookingId = UUID.randomUUID(),
            passengerId = UUID.randomUUID(),
            flightId = UUID.randomUUID(),
            travelDate = LocalDate.now()
        )
        whenever(journeyService.createJourney(any())).thenReturn(makeJourneyDTO())

        mockMvc.perform(
            post("/journeys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("BOOKED"))
    }

    @Test
    fun `POST journeys should return 409 when journey already exists`() {
        val request = CreateJourneyRequest(
            bookingId = UUID.randomUUID(),
            passengerId = UUID.randomUUID(),
            flightId = UUID.randomUUID(),
            travelDate = LocalDate.now()
        )
        whenever(journeyService.createJourney(any())).thenThrow(DuplicateJourneyException())

        mockMvc.perform(
            post("/journeys")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("CONFLICT"))
    }

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `PATCH flight status should return 204 for AIRPORT_ADMIN`() {
        val flightId = UUID.randomUUID()
        val request = UpdateJourneyStatusRequest(status = JourneyStatus.CANCELLED)
        doNothing().whenever(journeyService).updateJourneysByFlightStatus(any(), any())

        mockMvc.perform(
            patch("/journeys/flight/$flightId/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isNoContent)
    }

    @Test
    @WithMockUser(roles = ["CHECKIN_AGENT"])
    fun `PATCH booking passenger status should return 204 for CHECKIN_AGENT`() {
        val bookingId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val request = UpdateJourneyStatusRequest(status = JourneyStatus.CHECKED_IN)
        whenever(journeyService.updateJourneyByBookingAndPassenger(any(), any(), any()))
            .thenReturn(makeJourneyDTO())

        mockMvc.perform(
            patch("/journeys/booking/$bookingId/passenger/$passengerId/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isNoContent)
    }

    @Test
    fun `PATCH booking status should return 204 for PASSENGER`() {
        val bookingId = UUID.randomUUID()
        val request = UpdateJourneyStatusRequest(status = JourneyStatus.CANCELLED)
        doNothing().whenever(journeyService).updateJourneysByBooking(any(), any())

        mockMvc.perform(
            patch("/journeys/booking/$bookingId/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isNoContent)
    }

    private fun makeJourneyDTO(id: UUID = UUID.randomUUID()) = JourneyDTO(
        id = id,
        bookingId = UUID.randomUUID(),
        passengerId = UUID.randomUUID(),
        flightId = UUID.randomUUID(),
        travelDate = LocalDate.now(),
        status = JourneyStatus.BOOKED,
        flightNumber = "TP101",
        createdAt = LocalDateTime.now(),
        history = emptyList()
    )
}
