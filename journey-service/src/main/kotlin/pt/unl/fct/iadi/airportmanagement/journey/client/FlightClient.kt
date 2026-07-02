package pt.unl.fct.iadi.airportmanagement.journey.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.journey.client.dto.FlightDTO
import java.util.UUID

@FeignClient(
    name = "flight-service",
    url = "\${clients.flight-service.url:}"
)
interface FlightClient {

    @GetMapping("/flights/{id}")
    fun getFlightById(@PathVariable id: UUID): FlightDTO
}
