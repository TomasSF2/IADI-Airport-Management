package pt.unl.fct.iadi.airportmanagement.airline.controller.dto

import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import java.util.UUID

data class AircraftTypeDTO(
    val id: UUID?,
    val modelName: String,
    val airlineIataCode: String,
)

fun AircraftType.toDTO() = AircraftTypeDTO(
    id = id,
    modelName = modelName,
    airlineIataCode = airline!!.iataCode,
)