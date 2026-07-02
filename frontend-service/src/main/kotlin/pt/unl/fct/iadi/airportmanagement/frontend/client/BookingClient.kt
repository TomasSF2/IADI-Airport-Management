package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.AssignSeatRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BookingDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BookingStatus
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.CreateBookingRequest
import java.util.UUID

@FeignClient(name = "booking-service", url = "\${api.gateway.url}")
interface BookingClient {

    @GetMapping("/bookings")
    fun getBookings(
        @RequestParam(required = false) flightId: UUID? = null,
        @RequestParam(required = false) passengerId: UUID? = null,
        @RequestParam(required = false) passengerEmail: String? = null,
        @RequestParam(required = false) status: BookingStatus? = null,
        @RequestParam(required = false) travelDate: String? = null
    ): List<BookingDTO>

    @GetMapping("/bookings/{id}")
    fun getBookingById(@PathVariable id: UUID): BookingDTO

    @PostMapping("/bookings")
    fun createBooking(@RequestBody request: CreateBookingRequest): BookingDTO

    @DeleteMapping("/bookings/{id}")
    fun cancelBooking(@PathVariable id: UUID): BookingDTO

    @PatchMapping("/bookings/{bookingId}/tickets/{ticketId}")
    fun assignSeat(
        @PathVariable bookingId: UUID,
        @PathVariable ticketId: UUID,
        @RequestBody request: AssignSeatRequest
    ): BookingDTO
}
