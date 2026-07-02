package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class JourneyDTO(
    val id: UUID?,
    val bookingId: UUID,
    val passengerId: UUID,
    val flightId: UUID,
    val travelDate: LocalDate,
    val status: JourneyStatus,
    val flightNumber: String?,
    val createdAt: LocalDateTime,
    val history: List<JourneyHistoryDTO> = emptyList()
)

data class JourneyHistoryDTO(
    val id: UUID?,
    val stateReached: JourneyStatus,
    val timestamp: LocalDateTime
)

enum class JourneyStatus {
    BOOKED,
    CHECKED_IN,
    BAGGAGE_DROPPED,
    IN_FLIGHT,
    ARRIVED,
    COMPLETED,
    CANCELLED
}
