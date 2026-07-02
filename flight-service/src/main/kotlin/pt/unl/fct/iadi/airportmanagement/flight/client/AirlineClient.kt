package pt.unl.fct.iadi.airportmanagement.flight.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import java.util.UUID

@FeignClient(
    name = "airline-service",
    url = "\${clients.airline-service.url:}"

)
interface AirlineClient {

    @GetMapping("/airlines/{iata}/aircraft-types/{id}")
    fun verifyAircraftType(
        @PathVariable("iata") airlineIataCode: String,
        @PathVariable("id") aircraftTypeId: UUID
    ): Boolean
}
