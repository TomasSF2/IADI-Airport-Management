package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.time.LocalDateTime
import java.util.UUID

enum class ItemStatus {
    REGISTERED,
    DROPPED,
    IN_TRANSIT,
    LOADED,
    LOST,
    FOUND,
    CLAIMED
}

data class BaggageClaimDTO(
    val id: UUID?,
    val passengerId: UUID,
    val bookingId: UUID,
    val flightId: UUID,
    val receiptIssued: Boolean,
    val createdAt: LocalDateTime,
    val items: List<BaggageItemDTO> = emptyList()
)

data class BaggageItemDTO(
    val id: UUID?,
    val claimId: UUID?,
    val tagNumber: String,
    val status: ItemStatus
)

data class OpenBaggageClaimRequest(
    val passengerId: UUID,
    val bookingId: UUID,
    val flightId: UUID
)

data class RegisterBaggageItemRequest(
    val tagNumber: String
)

data class UpdateBaggageItemStatusRequest(
    val status: ItemStatus
)