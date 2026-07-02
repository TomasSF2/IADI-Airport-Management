package pt.unl.fct.iadi.airportmanagement.booking.controller

import jakarta.validation.Valid
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.AssignSeatRequest
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.BookingDTO
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.CreateBookingRequest
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.security.IsAuthenticatedUser
import pt.unl.fct.iadi.airportmanagement.booking.security.IsPassenger
import pt.unl.fct.iadi.airportmanagement.booking.service.BookingService
import java.util.UUID

@RestController
@RequestMapping("/bookings")
class BookingController(
    private val bookingService: BookingService
): BookingAPI {

    override fun getBookings(
        @RequestParam(required = false) flightId: UUID?,
        @RequestParam(required = false) passengerId: UUID?,
        @RequestParam(required = false) passengerEmail: String?,
        @RequestParam(required = false) status: BookingStatus?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) travelDate: java.time.LocalDate?
    ): ResponseEntity<List<BookingDTO>> {
        return ResponseEntity.ok(bookingService.getBookings(
            flightId = flightId,
            passengerId = passengerId,
            passengerEmail = passengerEmail,
            status = status,
            travelDate = travelDate)
        )
    }

    override fun getBookingById(
        @PathVariable id: UUID
    ): ResponseEntity<BookingDTO> {
        return ResponseEntity.ok(bookingService.getBookingById(id))
    }

    override fun createBooking(@Valid @RequestBody request: CreateBookingRequest): ResponseEntity<BookingDTO> {
        val booking = bookingService.createBooking(request)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(booking.id.toString())
            .toUri()

        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(booking)
    }

    override fun deleteBooking(@PathVariable id: UUID): ResponseEntity<BookingDTO> {
        return ResponseEntity.ok(bookingService.cancelBooking(id))
    }

    override fun assignSeat(
        @PathVariable bookingId: UUID,
        @PathVariable ticketId: UUID,
        @Valid @RequestBody request: AssignSeatRequest
    ): ResponseEntity<BookingDTO> {
        return ResponseEntity
            .ok(bookingService
                .assignSeat(bookingId, ticketId, request.seatNumber)
            )
    }

}