package pt.unl.fct.iadi.airportmanagement.flight.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import pt.unl.fct.iadi.airportmanagement.flight.client.dto.UpdateJourneysByFlightStatusRequest
import java.util.UUID

@FeignClient(
    name = "journey-service",
    url = "\${clients.journey-service.url:}"
)
interface JourneyClient {

    @PatchMapping("/journeys/flight/{flightId}/status")
    fun updateJourneysByFlightStatus(
        @PathVariable flightId: UUID,
        @RequestBody request: UpdateJourneysByFlightStatusRequest
    )
}