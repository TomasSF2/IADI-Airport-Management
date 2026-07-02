package pt.unl.fct.iadi.airportmanagement.journey.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.journey.client.dto.BookingDTO
import java.util.UUID

@FeignClient(
    name = "booking-service",
    url = "\${clients.booking-service.url:}"
)
interface BookingClient {

    @GetMapping("/bookings")
    fun getBookings(
        @RequestParam(required = false) passengerId: UUID? = null
    ): List<BookingDTO>

    @GetMapping("/bookings/{id}")
    fun getBookingById(@PathVariable id: UUID): BookingDTO
}
