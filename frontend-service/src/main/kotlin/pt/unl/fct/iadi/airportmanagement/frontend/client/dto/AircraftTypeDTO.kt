package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.util.UUID

data class AircraftTypeDTO(
    val id: UUID?,
    val modelName: String,
    val airlineIataCode: String,
)