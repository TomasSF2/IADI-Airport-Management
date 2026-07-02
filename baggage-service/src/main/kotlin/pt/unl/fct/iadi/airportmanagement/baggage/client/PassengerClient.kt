package pt.unl.fct.iadi.airportmanagement.baggage.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.PassengerDTO
import java.util.UUID

@FeignClient(
    name = "user-service",
    url = "\${clients.user-service.url:}"
)
interface PassengerClient {
    @GetMapping("/passengers/{id}")
    fun getPassengerById(@PathVariable id: UUID): PassengerDTO
}
