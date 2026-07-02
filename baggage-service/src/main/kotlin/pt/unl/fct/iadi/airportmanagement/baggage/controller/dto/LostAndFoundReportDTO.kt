package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import pt.unl.fct.iadi.airportmanagement.baggage.model.LostAndFoundReport
import pt.unl.fct.iadi.airportmanagement.baggage.model.LostItemStatus
import java.time.LocalDateTime
import java.util.UUID

data class LostAndFoundReportDTO(
    val id: UUID?,
    val reportedByPassengerId: UUID,
    val baggageItemId: UUID?,
    val tagNumber: String?,
    val description: String,
    val status: LostItemStatus,
    val reportedAt: LocalDateTime,
    val resolvedAt: LocalDateTime?
)

fun LostAndFoundReport.toDTO(): LostAndFoundReportDTO = LostAndFoundReportDTO(
    id = id,
    reportedByPassengerId = reportedByPassengerId,
    baggageItemId = baggageItem?.id,
    tagNumber = baggageItem?.tagNumber,
    description = description,
    status = status,
    reportedAt = reportedAt,
    resolvedAt = resolvedAt
)
