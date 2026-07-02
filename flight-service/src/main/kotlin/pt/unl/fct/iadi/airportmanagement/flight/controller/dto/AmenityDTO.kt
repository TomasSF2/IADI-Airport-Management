package pt.unl.fct.iadi.airportmanagement.flight.controller.dto

import pt.unl.fct.iadi.airportmanagement.flight.model.Amenity
import java.util.UUID

data class AmenityDTO(
    val id: UUID?,
    val name: String,
    val description: String
)

fun Amenity.toDTO(): AmenityDTO {
    return AmenityDTO(
        id = this.id,
        name = this.name,
        description = this.description
    )
}
