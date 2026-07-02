package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.util.UUID

data class AmenityDTO(
    val id: UUID?,
    val name: String,
    val description: String
)
