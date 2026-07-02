package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import pt.unl.fct.iadi.airportmanagement.baggage.model.TransitRecord
import java.time.LocalDateTime
import java.util.UUID

data class TransitRecordDTO(
    val id: UUID?,
    val baggageItemId: UUID?,
    val handlingZoneId: UUID?,
    val terminal: String,
    val zoneType: String,
    val transitTime: LocalDateTime
)

fun TransitRecord.toDTO(): TransitRecordDTO = TransitRecordDTO(
    id = id,
    baggageItemId = baggageItem.id,
    handlingZoneId = handlingZone.id,
    terminal = handlingZone.terminal,
    zoneType = handlingZone.zoneType,
    transitTime = transitTime
)
