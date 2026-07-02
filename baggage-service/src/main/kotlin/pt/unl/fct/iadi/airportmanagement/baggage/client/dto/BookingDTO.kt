package pt.unl.fct.iadi.airportmanagement.baggage.client.dto

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

enum class BookingStatus {
    CONFIRMED,
    CHECKED_IN,
    CANCELLED
}

enum class TravelClass {
    ECONOMY,
    PREMIUM_ECONOMY,
    BUSINESS,
    FIRST
}

data class BookingDTO(
    val id: UUID?,
    val flightId: UUID,
    val travelDate: LocalDate,
    val createdByUsername: String,
    val createdByPassengerId: UUID,
    val status: BookingStatus,
    val createdAt: LocalDateTime,
    val passengerIds: Set<UUID>,
    val tickets: List<TicketDTO>
)

data class TicketDTO(
    val id: UUID?,
    val passengerId: UUID,
    val seatNumber: String?,
    val travelClass: TravelClass,
    val pricePaid: BigDecimal
)
