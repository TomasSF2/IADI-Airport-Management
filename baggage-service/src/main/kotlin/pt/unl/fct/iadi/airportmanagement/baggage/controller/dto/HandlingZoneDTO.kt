package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import pt.unl.fct.iadi.airportmanagement.baggage.model.HandlingZone
import java.util.UUID

data class HandlingZoneDTO(
    val id: UUID?,
    val terminal: String,
    val zoneType: String
)

fun HandlingZone.toDTO(): HandlingZoneDTO = HandlingZoneDTO(
    id = id,
    terminal = terminal,
    zoneType = zoneType
)
