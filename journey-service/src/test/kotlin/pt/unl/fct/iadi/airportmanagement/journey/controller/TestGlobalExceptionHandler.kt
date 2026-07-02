package pt.unl.fct.iadi.airportmanagement.journey.controller

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.journey.controller.exception.DuplicateJourneyException
import pt.unl.fct.iadi.airportmanagement.journey.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.journey.service.JourneyService

@WebMvcTest(JourneyController::class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = ["PASSENGER"])
class TestGlobalExceptionHandler {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var journeyService: JourneyService

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @Test
    fun `handleIllegalState should return 500 with INTERNAL_SERVER_ERROR error`() {
        whenever(journeyService.getMyJourneys()).thenThrow(IllegalStateException("Internal error"))

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isInternalServerError)
            .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
    }

    @Test
    fun `handleIllegalArgument should return 400 with BAD_REQUEST error`() {
        whenever(journeyService.getMyJourneys()).thenThrow(IllegalArgumentException("Bad argument"))

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
    }

    @Test
    fun `handleIllegalAccess should return 403 with FORBIDDEN error`() {
        whenever(journeyService.getMyJourneys()).thenAnswer { throw IllegalAccessException("Denied") }

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.error").value("FORBIDDEN"))
    }

    @Test
    fun `handleNoSuchElement should return 404 with NOT_FOUND error`() {
        whenever(journeyService.getMyJourneys()).thenThrow(NoSuchElementException("Not found"))

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("NOT_FOUND"))
    }

    @Test
    fun `handleDuplicateJourney should return 409 with CONFLICT error`() {
        whenever(journeyService.getMyJourneys()).thenThrow(DuplicateJourneyException())

        mockMvc.perform(get("/journeys"))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("CONFLICT"))
    }
}
