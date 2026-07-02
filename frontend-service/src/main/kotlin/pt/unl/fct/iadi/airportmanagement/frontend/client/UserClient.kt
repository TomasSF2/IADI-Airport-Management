package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.PassengerDTO
import java.util.UUID

@FeignClient(name = "user-service", url = "\${api.gateway.url}")
interface UserClient {

    @GetMapping("/passengers")
    fun getAllPassengers(): List<PassengerDTO>

    @GetMapping("/passengers/{id}")
    fun getPassengerById(@PathVariable id: UUID): PassengerDTO

    @GetMapping("/passengers/search")
    fun searchPassengers(
        @RequestParam(required = false) email: String? = null,
        @RequestParam(required = false) name: String? = null,
        @RequestParam(required = false) username: String? = null
    ): List<PassengerDTO>
}