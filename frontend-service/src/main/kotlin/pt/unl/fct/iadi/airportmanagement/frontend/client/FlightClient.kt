package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.AirportDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.AmenityDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.FlightDTO
import java.util.UUID

@FeignClient(name = "flight-client", url = "\${api.gateway.url}")
interface FlightClient {

    @PostMapping("/flights")
    fun createFlight(@RequestBody flight: FlightDTO): FlightDTO

    @GetMapping("/flights")
    fun getAllFlights(
        @RequestParam origin: String?,
        @RequestParam destination: String?,
        @RequestParam travelDate: String?
    ): List<FlightDTO>

    @GetMapping("/flights/{id}")
    fun getFlightById(@PathVariable id: UUID): FlightDTO

    @GetMapping("/flights/airports")
    fun getAllAirports(): List<AirportDTO>

    @GetMapping("/flights/amenities")
    fun getAllAmenities(): List<AmenityDTO>

    @PatchMapping("/flights/{id}")
    fun updateFlightStatus(
        @PathVariable id: UUID,
        @RequestParam("status") status: String
    ): FlightDTO
}
