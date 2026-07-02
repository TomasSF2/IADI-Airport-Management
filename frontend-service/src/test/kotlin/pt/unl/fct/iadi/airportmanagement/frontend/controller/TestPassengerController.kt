package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.model
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.view

import org.mockito.kotlin.whenever
import org.springframework.test.context.bean.override.mockito.MockitoBean
import pt.unl.fct.iadi.airportmanagement.frontend.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.JourneyStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@WebMvcTest(PassengerController::class)
class TestPassengerController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var journeyClient: JourneyClient

    @Test
    @WithMockUser
    fun `GET myJourneys should return list view`() {
        whenever(journeyClient.getMyJourneys()).thenReturn(emptyList())

        mockMvc.perform(get("/journeys/my"))
            .andExpect(status().isOk)
            .andExpect(view().name("journeys/list"))
    }

    @Test
    @WithMockUser
    fun `GET journeyDetails should return details view`() {
        val id = UUID.randomUUID()
        val journey = JourneyDTO(
            id = id,
            bookingId = UUID.randomUUID(),
            passengerId = UUID.randomUUID(),
            flightId = UUID.randomUUID(),
            travelDate = LocalDate.now(),
            status = JourneyStatus.BOOKED,
            flightNumber = "TP123",
            createdAt = LocalDateTime.now()
        )
        whenever(journeyClient.getJourneyById(id)).thenReturn(journey)

        mockMvc.perform(get("/journeys/{id}", id))
            .andExpect(status().isOk)
            .andExpect(view().name("journeys/details"))
            .andExpect(model().attribute("journey", journey))
    }
}
