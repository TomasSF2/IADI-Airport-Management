package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import org.springframework.format.annotation.DateTimeFormat
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

enum class BookingStatus {
    CONFIRMED,
    CANCELLED,
    CHECKED_IN
}

enum class TravelClass {
    ECONOMY,
    PREMIUM_ECONOMY,
    BUSINESS,
    FIRST
}

data class CreateBookingRequest(
    val flightId: UUID,
    @field:DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    val travelDate: LocalDate,
    val passengerIds: Set<UUID> = emptySet(),
    val travelClass: TravelClass = TravelClass.ECONOMY,
    val pricePaid: BigDecimal = BigDecimal.ZERO
)

data class BookingDTO(
    val id: UUID?,
    val flightId: UUID,
    val travelDate: java.time.LocalDate,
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

data class AssignSeatRequest(
    val seatNumber: String
)
