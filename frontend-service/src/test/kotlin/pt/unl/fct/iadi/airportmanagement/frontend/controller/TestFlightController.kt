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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.AirlineClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.*
import java.time.LocalTime
import java.util.*

@WebMvcTest(FlightController::class)
@WithMockUser
class TestFlightController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var flightClient: FlightClient

    @MockitoBean
    private lateinit var airlineClient: AirlineClient

    @Test
    fun `GET searchForm should return search view`() {
        whenever(flightClient.getAllAirports())
            .thenReturn(emptyList())

        mockMvc.perform(get("/flights/search"))
            .andExpect(status().isOk)
            .andExpect(view()
                .name("flights/search")
            )
    }

    @Test
    fun `GET listFlights should return list view`() {
        val flight = createSampleFlight(UUID.randomUUID())
        whenever(flightClient.getAllFlights(
            anyOrNull(),
            anyOrNull(),
            anyOrNull())
        ).thenReturn(listOf(flight))

        mockMvc.perform(get("/flights")
            .param("origin", "LIS")
            .param("destination", "OPO")
            .param("date", "2026-05-10"))
            .andExpect(status().isOk)
            .andExpect(view()
                .name("flights/list")
            )
            .andExpect(model()
                .attributeExists("flights")
            )
    }

    @Test
    @WithMockUser(roles = ["AIRLINE_REPRESENTATIVE"])
    fun `GET createForm should return create view`() {
        whenever(flightClient.getAllAirports())
            .thenReturn(emptyList())
        whenever(airlineClient.getAllAircraftTypes(any()))
            .thenReturn(emptyList())
        whenever(flightClient.getAllAmenities())
            .thenReturn(emptyList())

        mockMvc.perform(get("/flights/create"))
            .andExpect(status().isOk)
            .andExpect(view()
                .name("flights/create")
            )
    }

    @Test
    @WithMockUser(roles = ["AIRLINE_REPRESENTATIVE"])
    fun `POST createFlight should return success view`() {
        whenever(flightClient.createFlight(any())).thenReturn(createSampleFlight(UUID.randomUUID()))

        mockMvc.perform(post("/flights")
            .with(csrf())
            .param("flightNumber", "TP123")
            .param("airlineIataCode", "TP")
            .param("aircraftTypeId", UUID.randomUUID().toString())
            .param("departureAirportCode", "LIS")
            .param("arrivalAirportCode", "OPO")
            .param("plannedDepartureTime", "10:00")
            .param("plannedArrivalTime", "12:00")
            .param("daysOfOperations", "MONDAY"))
            .andExpect(status().isOk)
            .andExpect(view().name("flights/success"))

        verify(flightClient).createFlight(any())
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
