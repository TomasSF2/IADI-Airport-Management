package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import pt.unl.fct.iadi.airportmanagement.baggage.model.ItemStatus
import pt.unl.fct.iadi.airportmanagement.baggage.model.LostItemStatus
import java.time.LocalDateTime
import java.util.UUID

data class OpenBaggageClaimRequest(
    @field:NotNull(message = "Passenger id is required")
    val passengerId: UUID,

    @field:NotNull(message = "Booking id is required")
    val bookingId: UUID,

    @field:NotNull(message = "Flight id is required")
    val flightId: UUID
)

data class RegisterBaggageItemRequest(
    @field:NotBlank(message = "Tag number is required")
    val tagNumber: String
)

data class CreateHandlingZoneRequest(
    @field:NotBlank(message = "Terminal is required")
    val terminal: String,

    @field:NotBlank(message = "Zone type is required")
    val zoneType: String
)

data class UpdateHandlingZoneRequest(
    @field:NotBlank(message = "Terminal is required")
    val terminal: String,

    @field:NotBlank(message = "Zone type is required")
    val zoneType: String
)

data class RecordTransitRequest(
    @field:NotNull(message = "Handling zone id is required")
    val handlingZoneId: UUID,

    val transitTime: LocalDateTime? = null
)

data class ReportMissingItemRequest(
    val reportedByPassengerId: UUID? = null,

    val baggageItemId: UUID? = null,

    @field:NotBlank(message = "Description is required")
    val description: String
)

data class MatchLostAndFoundRequest(
    @field:NotNull(message = "Baggage item id is required")
    val baggageItemId: UUID
)

data class UpdateLostAndFoundStatusRequest(
    @field:NotNull(message = "Status is required")
    val status: LostItemStatus
)

data class UpdateBaggageItemStatusRequest(
    @field:NotNull(message = "Status is required")
    val status: ItemStatus
)
