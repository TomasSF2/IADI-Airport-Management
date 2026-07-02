package pt.unl.fct.iadi.airportmanagement.airline.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import pt.unl.fct.iadi.airportmanagement.airline.controller.dto.AircraftTypeDTO
import java.util.UUID

@Tag(name = "Airlines", description = "Airline and Aircraft Type management API")
interface AirlineAPI {

    @Operation(
        operationId = "verifyAircraftType",
        summary = "Verify if aircraft type exists for airline",
    )
    @RequestMapping(
        value = ["/airlines/{iata}/aircraft-types/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.GET]
    )
    fun verifyAircraftType(@PathVariable iata: String, @PathVariable id: UUID): ResponseEntity<Boolean>

    @Operation(
        operationId = "getAllAircraftTypes",
        summary = "Get all aircraft types from a airline"
    )
    @RequestMapping(
        value = ["/airlines/{iata}/aircraft-types"],
        produces = ["application/json"],
        method = [RequestMethod.GET]
    )
    fun getAllAircraftTypes(
        @PathVariable iata: String,
    ): ResponseEntity<List<AircraftTypeDTO>>
}