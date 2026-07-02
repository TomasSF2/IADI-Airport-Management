package pt.unl.fct.iadi.airportmanagement.journey.controller.dto

import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import java.time.LocalDateTime
import java.util.UUID

data class JourneyHistoryDTO(
    val id: UUID?,
    val stateReached: JourneyStatus,
    val timestamp: LocalDateTime
)