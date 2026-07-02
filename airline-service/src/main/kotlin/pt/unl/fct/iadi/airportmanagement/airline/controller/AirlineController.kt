package pt.unl.fct.iadi.airportmanagement.airline.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import pt.unl.fct.iadi.airportmanagement.airline.controller.dto.AircraftTypeDTO
import pt.unl.fct.iadi.airportmanagement.airline.security.IsAirlineRepresentative
import pt.unl.fct.iadi.airportmanagement.airline.service.AirlineService
import java.util.UUID

@RestController
class AirlineController(
    private val airlineService: AirlineService,
) : AirlineAPI {

    @IsAirlineRepresentative
    override fun verifyAircraftType(@PathVariable iata: String, @PathVariable id: UUID): ResponseEntity<Boolean> {
        return ResponseEntity.ok(airlineService.verifyAircraftType(iata, id))
    }

    @IsAirlineRepresentative
    override fun getAllAircraftTypes(iata: String): ResponseEntity<List<AircraftTypeDTO>> {
        return ResponseEntity.ok(airlineService.getAllAircraftTypes(iata))
    }
}