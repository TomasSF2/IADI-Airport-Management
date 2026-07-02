package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.JourneyDTO
import java.util.UUID

@FeignClient(name = "journey-service",
    url = "\${api.gateway.url}"
)
interface JourneyClient {

    @GetMapping("/journeys")
    fun getMyJourneys(): List<JourneyDTO>

    @GetMapping("/journeys/{id}")
    fun getJourneyById(@PathVariable id: UUID): JourneyDTO
}