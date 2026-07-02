package pt.unl.fct.iadi.airportmanagement.user.controller.dto

import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import java.util.UUID

data class PassengerDTO(
    val id: UUID?,
    val name: String,
    val email: String,
    val username: String?
)

fun Passenger.toDTO() = PassengerDTO(
    id = id,
    name = name,
    email = email,
    username = user?.username
)