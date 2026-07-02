package pt.unl.fct.iadi.airportmanagement.journey.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.CreateJourneyRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.UpdateJourneyStatusRequest
import pt.unl.fct.iadi.airportmanagement.journey.security.IsAirlineRepresentative
import pt.unl.fct.iadi.airportmanagement.journey.security.IsAirportAdmin
import pt.unl.fct.iadi.airportmanagement.journey.security.IsCheckinAgent
import pt.unl.fct.iadi.airportmanagement.journey.security.IsPassenger
import pt.unl.fct.iadi.airportmanagement.journey.service.JourneyService
import java.util.UUID

@RestController
@RequestMapping("/journeys")
class JourneyController(
    val journeyService: JourneyService
): JourneyAPI{

    override fun getMyJourneys(): ResponseEntity<List<JourneyDTO>> {
        return ResponseEntity.ok(journeyService.getMyJourneys())
    }

    override fun getJourneyById(id: UUID): ResponseEntity<JourneyDTO> {
        return ResponseEntity.ok(journeyService.getJourneyById(id))
    }

    override fun createJourney(journeyDTO:  CreateJourneyRequest): ResponseEntity<JourneyDTO> {
        return ResponseEntity.ok(journeyService.createJourney(journeyDTO))
    }

    override fun updateJourneysByFlightStatus(
        flightId: UUID,
        request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void> {
        journeyService.updateJourneysByFlightStatus(flightId, request.status)
        return ResponseEntity.noContent().build()
    }

    override fun updateJourneyByBookingAndPassenger(
        bookingId: UUID,
        passengerId: UUID,
        request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void> {
        journeyService.updateJourneyByBookingAndPassenger(
            bookingId = bookingId,
            passengerId = passengerId,
            status = request.status
        )

        return ResponseEntity.noContent().build()
    }

    override fun updateJourneysByBooking(
        bookingId: UUID,
        request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void> {
        journeyService.updateJourneysByBooking(
            bookingId = bookingId,
            status = request.status
        )

        return ResponseEntity.noContent().build()    }
}