package pt.unl.fct.iadi.airportmanagement.booking.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.AssignSeatRequest
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.BookingDTO
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.CreateBookingRequest
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.security.IsAuthenticatedUser
import java.time.LocalDate
import java.util.UUID

import pt.unl.fct.iadi.airportmanagement.booking.security.IsCheckinAgentOrAdmin
import pt.unl.fct.iadi.airportmanagement.booking.security.IsPassenger

@Tag(name = "Bookings", description = "Booking management API")
interface BookingAPI {

    @IsAuthenticatedUser
    @Operation(
        operationId = "getBookings",
        summary = "Find all bookings",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Bookings retrieved successfully "
        ),
    )
    @RequestMapping(
        produces = ["application/json"],
        method = [RequestMethod.GET],
    )
    fun getBookings(
        @RequestParam(required = false) flightId: UUID?,
        @RequestParam(required = false) passengerId: UUID?,
        @RequestParam(required = false) passengerEmail: String?,
        @RequestParam(required = false) status: BookingStatus?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) travelDate: LocalDate?
    ): ResponseEntity<List<BookingDTO>>

    @IsAuthenticatedUser
    @Operation(
        operationId = "getBookingById",
        summary = "Find a booking by id",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Booking retrieved successfully",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Booking not found"
        ),
        ApiResponse(
            responseCode = "409",
            description = "Access denied"
        )
    )
    @RequestMapping(
        value = ["/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.GET],
    )
    fun getBookingById(
        @PathVariable id: UUID
    ): ResponseEntity<BookingDTO>

    @IsPassenger
    @Operation(
        operationId = "createBooking",
        summary = "Create a booking",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "201",
            description = "Booking created successfully",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Passenger or flight not found"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Invalid flight status"
        ),
        ApiResponse(
            responseCode = "503",
            description = "Could not verify passenger or flight with client"
        )
    )
    @RequestMapping(
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.POST],
    )
    fun createBooking(
        @Valid @RequestBody request: CreateBookingRequest
    ): ResponseEntity<BookingDTO>

    @IsPassenger
    @Operation(
        operationId = "deleteBooking",
        summary = "Cancel a booking",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Booking cancelled successfully",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Booking not found"
        ),
        ApiResponse(
            responseCode = "403",
            description = "Access denied"
        ),
        ApiResponse(
            responseCode = "400",
            description = "Booking cannot be cancelled"
        )
    )
    @RequestMapping(
        value = ["/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.DELETE],
    )
    fun deleteBooking(
        @PathVariable id: UUID
    ): ResponseEntity<BookingDTO>

    @IsCheckinAgentOrAdmin
    @Operation(
        operationId = "assignSeat",
        summary = "Assign a seat to a passenger ticket (check-in)",
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Seat assigned successfully"),
        ApiResponse(responseCode = "404", description = "Booking or ticket not found"),
        ApiResponse(responseCode = "400", description = "Seat already taken or booking cancelled"),
        ApiResponse(responseCode = "403", description = "Access denied")
    )
    @RequestMapping(
        value = ["/{bookingId}/tickets/{ticketId}"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH],
    )
    fun assignSeat(
        @PathVariable bookingId: UUID,
        @PathVariable ticketId: UUID,
        @Valid @RequestBody request: AssignSeatRequest
    ): ResponseEntity<BookingDTO>

}