package pt.unl.fct.iadi.airportmanagement.journey.controller.dto

import java.time.LocalDate
import java.util.UUID

data class CreateJourneyRequest(
    val bookingId: UUID,
    val passengerId: UUID,
    val flightId: UUID,
    val travelDate: LocalDate
)