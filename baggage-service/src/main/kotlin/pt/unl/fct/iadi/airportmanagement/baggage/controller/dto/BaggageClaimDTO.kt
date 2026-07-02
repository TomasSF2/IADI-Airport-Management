package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageClaim
import java.time.LocalDateTime
import java.util.UUID

data class BaggageClaimDTO(
    val id: UUID?,
    val passengerId: UUID,
    val bookingId: UUID,
    val flightId: UUID,
    val receiptIssued: Boolean,
    val createdAt: LocalDateTime,
    val items: List<BaggageItemDTO> = emptyList()
)

fun BaggageClaim.toDTO(includeItems: Boolean = true): BaggageClaimDTO = BaggageClaimDTO(
    id = id,
    passengerId = passengerId,
    bookingId = bookingId,
    flightId = flightId,
    receiptIssued = receiptIssued,
    createdAt = createdAt,
    items = if (includeItems) items.sortedBy { it.tagNumber }.map { it.toDTO(includeClaim = false) } else emptyList()
)
