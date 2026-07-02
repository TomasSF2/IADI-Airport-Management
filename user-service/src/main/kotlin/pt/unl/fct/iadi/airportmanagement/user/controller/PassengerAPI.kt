package pt.unl.fct.iadi.airportmanagement.user.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.PassengerDTO
import java.util.UUID

@Tag(name = "Passengers", description = "Passenger management API")
interface PassengerAPI {

    @Operation(summary = "Get all passengers")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Passengers retrieved successfully")
    )
    @RequestMapping(value = [""], produces = ["application/json"], method = [RequestMethod.GET])
    fun getAllPassengers(): ResponseEntity<List<PassengerDTO>>

    @Operation(summary = "Search passengers by name, email, or username")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Search results returned successfully")
    )
    @RequestMapping(value = ["/search"], produces = ["application/json"], method = [RequestMethod.GET])
    fun searchPassengers(
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) username: String?
    ): ResponseEntity<List<PassengerDTO>>

    @Operation(summary = "Get passenger by id")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Passenger retrieved successfully"),
        ApiResponse(responseCode = "404", description = "Passenger not found")
    )
    @RequestMapping(value = ["/{id}"], produces = ["application/json"], method = [RequestMethod.GET])
    fun getPassengerById(@PathVariable id: UUID): ResponseEntity<PassengerDTO>
}