package pt.unl.fct.iadi.airportmanagement.flight.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AirportDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AmenityDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import java.time.LocalDate
import java.util.UUID

import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirlineRepresentative
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirlineRepresentativeForCorrectAirline
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirportAdmin
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAuthenticatedUser
import pt.unl.fct.iadi.airportmanagement.flight.security.IsPassengerOrAirlineRepresentativeOrAdmin

@Tag(name = "Flights", description = "Flight management API")
interface FlightAPI {

    @IsAirlineRepresentativeForCorrectAirline
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create a new flight",
        description = "Allows an airline representative to create a new flight for their airline.")
    @ApiResponse(
        responseCode = "201",
        description = "Flight created successfully")
    @ApiResponse(
        responseCode = "403",
        description = "Forbidden - Representative must belong to the airline and only create flights for it")
    @ApiResponse(
        responseCode = "400",
        description = "Bad Request - Invalid airline or aircraft type")
    fun createFlight(@Valid @RequestBody flightDTO: FlightDTO): ResponseEntity<FlightDTO>

    @IsAuthenticatedUser
    @GetMapping
    @Operation(
        summary = "Search flights",
        description = "Allows a passenger to search for non-cancelled flights by origin airport, destination airport, and travel date.")
    @ApiResponse(
        responseCode = "200",
        description = "Matching flights returned successfully")
    @ApiResponse(
        responseCode = "403",
        description = "Forbidden - Only passengers can search for flights")
   fun getAllFlights(
        @RequestParam origin: String?,
        @RequestParam destination: String?,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) travelDate: LocalDate?
    ): ResponseEntity<List<FlightDTO>>

   @IsAuthenticatedUser
   @Operation(
       operationId = "getFlightById",
       summary = "Get a flight by id",
   )
   @ApiResponses(
       ApiResponse(
           responseCode = "200",
           description = "Flight retrieved successfully"
       ),
       ApiResponse(
           responseCode = "404",
           description = "Flight not found"
       )
   )
   @RequestMapping(
       value = ["/{id}"],
       produces = ["application/json"],
       method = [RequestMethod.GET]
   )
   fun getFlightById(@PathVariable id: UUID): ResponseEntity<FlightDTO?>

   @IsAuthenticatedUser
   @Operation(
       operationId = "getAllAirports",
       summary = "Get all airports",
   )
   @ApiResponses(
       ApiResponse(
           responseCode = "200",
           description = "Airports retrieved successfully"
       )
   )
   @RequestMapping(
       value = ["/airports"],
       produces = ["application/json"],
       method = [RequestMethod.GET]
   )
   fun getAllAirports(): ResponseEntity<List<AirportDTO>>

    @IsPassengerOrAirlineRepresentativeOrAdmin
    @Operation(
        operationId = "getAllAmenities",
        summary = "Get all amenities",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Amenities retrieved successfully"
        )
    )
    @RequestMapping(
        value = ["/amenities"],
        produces = ["application/json"],
        method = [RequestMethod.GET]
    )
    fun getAllAmenities(): ResponseEntity<List<AmenityDTO>>

    @IsAirportAdmin
    @Operation(
        operationId = "updateFlightStatus",
        summary = "Update a flight status",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Flight status updated successfully"
        ),
        ApiResponse(
            responseCode = "404",
            description = "Flight not found"
        )
    )
    @RequestMapping(
        value = ["/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH]
    )
    fun updateFlightStatus(
        @PathVariable id: UUID,
        @RequestParam("status") status: FlightStatus
    ): ResponseEntity<FlightDTO>
}
