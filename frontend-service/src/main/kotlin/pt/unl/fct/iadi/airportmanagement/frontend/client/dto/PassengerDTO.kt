package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.util.UUID

data class PassengerDTO(
    val id: UUID?,
    val name: String,
    val email: String
)
