package pt.unl.fct.iadi.airportmanagement.booking.client

import jakarta.validation.Valid
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.UpdateJourneyStatusRequest
import java.util.UUID

@FeignClient(
    name = "journey-service",
    url = "\${clients.journey-service.url:}"
)
interface JourneyClient {

    @PostMapping("/journeys")
    fun createJourney(@Valid @RequestBody journey: JourneyDTO): ResponseEntity<JourneyDTO>

    @PatchMapping("/journeys/booking/{bookingId}/passenger/{passengerId}/status")
    fun updateJourneyByBookingAndPassenger(
        @PathVariable bookingId: UUID,
        @PathVariable passengerId: UUID,
        @RequestBody request: UpdateJourneyStatusRequest
    )

    @PatchMapping("/journeys/booking/{bookingId}/status")
    fun updateJourneysByBooking(
        @PathVariable bookingId: UUID,
        @RequestBody request: UpdateJourneyStatusRequest
    )
}