package pt.unl.fct.iadi.airportmanagement.booking.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.PassengerDTO
import org.springframework.web.bind.annotation.RequestParam
import java.util.UUID

@FeignClient(
    name = "user-service",
    url = "\${clients.user-service.url:}"
)
interface PassengerClient {
    @GetMapping("/passengers/{id}")
    fun getPassengerById(@PathVariable id: UUID): PassengerDTO

    @GetMapping("/passengers/search")
    fun searchPassengers(
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) email: String?
    ): List<PassengerDTO>
}