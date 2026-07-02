package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.*
import java.time.LocalTime
import java.util.*

@WebMvcTest(AdminController::class)
class TestAdminController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var flightClient: FlightClient

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `GET manageFlights should return list view in admin mode`() {
        whenever(flightClient.getAllFlights(
            anyOrNull(), anyOrNull(), anyOrNull()))
            .thenReturn(emptyList())

        mockMvc.perform(get("/admin/flights"))
            .andExpect(status().isOk)
            .andExpect(view().name("flights/list"))
            .andExpect(model().attribute("adminMode", true))
    }

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `GET updateFlightForm should return update view`() {
        val id = UUID.randomUUID()
        val flight = createSampleFlight(id)
        whenever(flightClient.getFlightById(id))
            .thenReturn(flight)

        mockMvc.perform(get("/admin/flights/{id}/update", id))
            .andExpect(status().isOk)
            .andExpect(view().name("flights/update"))
            .andExpect(model().attribute("flight", flight))
    }

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `PATCH updateFlightStatus should redirect to manage flights`() {
        val id = UUID.randomUUID()

        mockMvc.perform(patch("/admin/flights/{id}", id)
            .with(csrf())
            .param("status", "DEPARTED"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/admin/flights"))

        verify(flightClient).updateFlightStatus(id, "DEPARTED")
    }

    @Test
    @WithMockUser(roles = ["AIRPORT_ADMIN"])
    fun `GET checkinDashboard should redirect to checkin`() {
        mockMvc.perform(get("/admin/checkin"))
            .andExpect(status().is3xxRedirection)
            .andExpect(redirectedUrl("/checkin"))
    }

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
