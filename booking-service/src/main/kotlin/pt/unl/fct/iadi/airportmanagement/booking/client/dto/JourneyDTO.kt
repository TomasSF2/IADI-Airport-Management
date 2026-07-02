package pt.unl.fct.iadi.airportmanagement.booking.client.dto

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class JourneyDTO(
    val bookingId: UUID,
    val passengerId: UUID,
    val flightId: UUID,
    val travelDate: LocalDate,
)