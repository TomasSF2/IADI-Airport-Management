package pt.unl.fct.iadi.airportmanagement.flight.controller

import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AirportDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AmenityDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirlineRepresentative
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirlineRepresentativeForCorrectAirline
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirportAdmin
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAuthenticatedUser
import pt.unl.fct.iadi.airportmanagement.flight.security.IsPassengerOrAirlineRepresentativeOrAdmin
import pt.unl.fct.iadi.airportmanagement.flight.service.FlightService
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/flights")
class FlightController(private val flightService: FlightService) : FlightAPI {

    override fun createFlight(@Valid @RequestBody flightDTO: FlightDTO): ResponseEntity<FlightDTO> {
        val flight = flightService.createFlight(flightDTO)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(flight.id).toUri()

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .location(location)
            .body(flight)
    }

    override fun getAllFlights(
        @RequestParam origin: String?,
        @RequestParam destination: String?,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) travelDate: LocalDate?
    ): ResponseEntity<List<FlightDTO>> {
        return ResponseEntity.ok(
            flightService.getAllFlights(origin, destination, travelDate)
        )
    }

    override fun getFlightById(@PathVariable id: UUID): ResponseEntity<FlightDTO?> {
        return ResponseEntity.ok(flightService.getFlightById(id))
    }

    override fun getAllAirports(): ResponseEntity<List<AirportDTO>> {
        return ResponseEntity.ok(flightService.getAllAirports())
    }

    override fun getAllAmenities(): ResponseEntity<List<AmenityDTO>> {
        return ResponseEntity.ok(flightService.getAllAmenities())
    }

    override fun updateFlightStatus(
        id: UUID,
        status: FlightStatus
    ): ResponseEntity<FlightDTO> {
        return ResponseEntity.ok(flightService.updateFlightStatus(id, status))
    }

}
