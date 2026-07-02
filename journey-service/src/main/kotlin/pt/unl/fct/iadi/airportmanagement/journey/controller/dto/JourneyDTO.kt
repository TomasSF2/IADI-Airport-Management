package pt.unl.fct.iadi.airportmanagement.journey.controller.dto

import pt.unl.fct.iadi.airportmanagement.journey.client.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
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

fun Journey.toDTO(flight: FlightDTO? = null) = JourneyDTO(
    id = id,
    bookingId = bookingId,
    passengerId = passengerId,
    flightId = flightId,
    travelDate = travelDate,
    status = status,
    flightNumber = flight?.flightNumber,
    createdAt = createdAt,
    history = history.map {
        JourneyHistoryDTO(
            id = it.id,
            stateReached = it.stateReached,
            timestamp = it.timestamp
        )
    }
)
