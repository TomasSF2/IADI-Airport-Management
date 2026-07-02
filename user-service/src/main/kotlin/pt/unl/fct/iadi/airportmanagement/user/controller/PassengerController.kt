package pt.unl.fct.iadi.airportmanagement.user.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.PassengerDTO
import pt.unl.fct.iadi.airportmanagement.user.security.IsCheckinAgentOrAdmin
import pt.unl.fct.iadi.airportmanagement.user.security.IsPassengerOrCheckinAgentOrAdmin
import pt.unl.fct.iadi.airportmanagement.user.service.PassengerService
import java.util.UUID

@RestController
@RequestMapping("/passengers")
class PassengerController(
    private val passengerService: PassengerService
) : PassengerAPI {

    @IsCheckinAgentOrAdmin
    override fun getAllPassengers(): ResponseEntity<List<PassengerDTO>> =
        ResponseEntity.ok(passengerService.getAllPassengers())

    @IsPassengerOrCheckinAgentOrAdmin
    override fun searchPassengers(
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) name: String?,
        @RequestParam(required = false) username: String?
    ): ResponseEntity<List<PassengerDTO>> =
        ResponseEntity.ok(passengerService.searchPassengers(email, name, username))

    @IsPassengerOrCheckinAgentOrAdmin
    override fun getPassengerById(id: UUID): ResponseEntity<PassengerDTO> =
        ResponseEntity.ok(passengerService.getPassengerById(id))
}