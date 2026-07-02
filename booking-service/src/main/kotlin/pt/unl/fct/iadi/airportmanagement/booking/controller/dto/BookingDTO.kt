package pt.unl.fct.iadi.airportmanagement.booking.controller.dto

import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import java.time.LocalDateTime
import java.util.UUID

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
fun Booking.toDTO() = BookingDTO(
    id = id,
    flightId = flightId,
    travelDate = travelDate,
    createdByUsername = createdByUsername,
    createdByPassengerId = createdByPassengerId,
    status = status,
    createdAt = createdAt,
    passengerIds = tickets
        .map { it.passengerId }
        .toSortedSet(),
    tickets = tickets
        .sortedBy { it.passengerId }
        .map { it.toDTO() }
)