package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.AircraftTypeDTO

@FeignClient(
    name = "airline-service",
    url = "\${api.gateway.url}"

)
interface AirlineClient {
    @GetMapping("/airlines/{iata}/aircraft-types")
    fun getAllAircraftTypes(@PathVariable iata: String): List<AircraftTypeDTO>
}