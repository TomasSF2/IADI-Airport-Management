package pt.unl.fct.iadi.airportmanagement.baggage.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.BookingDTO
import java.util.UUID

@FeignClient(
    name = "booking-service",
    url = "\${clients.booking-service.url:}"
)
interface BookingClient {
    @GetMapping("/bookings/{id}")
    fun getBookingById(@PathVariable id: UUID): BookingDTO
}
