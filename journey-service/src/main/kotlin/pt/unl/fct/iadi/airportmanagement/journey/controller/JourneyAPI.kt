package pt.unl.fct.iadi.airportmanagement.journey.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.CreateJourneyRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.UpdateJourneyStatusRequest
import pt.unl.fct.iadi.airportmanagement.journey.security.IsAirportAdmin
import pt.unl.fct.iadi.airportmanagement.journey.security.IsCheckinAgent
import pt.unl.fct.iadi.airportmanagement.journey.security.IsCheckinAgentOrBaggageHandler
import pt.unl.fct.iadi.airportmanagement.journey.security.IsPassenger
import java.util.UUID

@Tag(name = "Journeys", description = "Passenger journey tracking API")
interface JourneyAPI {

    @IsPassenger
    @Operation(
        summary = "List the current passenger's journey history")
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Journeys retrieved successfully"
        )
    )
    @RequestMapping(
        produces = ["application/json"],
        method = [RequestMethod.GET]
    )
    fun getMyJourneys(): ResponseEntity<List<JourneyDTO>>

    @IsPassenger
    @Operation(
        summary = "Find a journey by id"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Journey retrieved successfully"
        ),
        ApiResponse(
            responseCode = "404",
            description = "Journey not found"
        ),
        ApiResponse(
            responseCode = "403",
            description = "Access denied"
        )
    )
    @RequestMapping(
        value = ["/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.GET]
    )
    fun getJourneyById(@PathVariable id: UUID): ResponseEntity<JourneyDTO>

    @IsPassenger
    @Operation(
        summary = "Create a passenger's journey"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "201",
            description = "Journey created successfully"
        ),
        ApiResponse(
            responseCode = "409",
            description = "Journey already exists"
        )
    )
    @RequestMapping(
        produces = ["application/json"],
        method = [RequestMethod.POST]
    )
    fun createJourney(@Valid @RequestBody journeyDTO: CreateJourneyRequest): ResponseEntity<JourneyDTO>

    @IsAirportAdmin
    @Operation(
        summary = "Update journey status"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "204",
            description = "Journey status updated"
        ),
    )
    @RequestMapping(
        value = ["/flight/{flightId}/status"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH]
    )
    fun updateJourneysByFlightStatus(
        @PathVariable flightId: UUID,
        @Valid @RequestBody request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void>

    @IsCheckinAgentOrBaggageHandler
    @Operation(
        summary = "Update journey status"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "204",
            description = "Journey status updated"
        ),
    )
    @RequestMapping(
        value = ["/booking/{bookingId}/passenger/{passengerId}/status"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH]
    )
    fun updateJourneyByBookingAndPassenger(
        @PathVariable bookingId: UUID,
        @PathVariable passengerId: UUID,
        @RequestBody request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void>

    @IsPassenger
    @Operation(
        summary = "Update journey status"
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "204",
            description = "Journey status updated"
        ),
    )
    @RequestMapping(
        value = ["/booking/{bookingId}/status"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH]
    )
    fun updateJourneysByBooking(
        @PathVariable bookingId: UUID,
        @RequestBody request: UpdateJourneyStatusRequest
    ): ResponseEntity<Void>

}
