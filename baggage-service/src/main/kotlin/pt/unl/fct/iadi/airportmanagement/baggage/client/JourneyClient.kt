package pt.unl.fct.iadi.airportmanagement.baggage.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.UpdateJourneyStatusRequest
import java.util.UUID

@FeignClient(
    name = "journey-service",
    url = "\${clients.journey-service.url:}"
)
interface JourneyClient {
    @PatchMapping("/journeys/booking/{bookingId}/passenger/{passengerId}/status")
    fun updateJourneyByBookingAndPassenger(
        @PathVariable bookingId: UUID,
        @PathVariable passengerId: UUID,
        @RequestBody request: UpdateJourneyStatusRequest
    )
}
