package pt.unl.fct.iadi.airportmanagement.journey.controller.dto

import jakarta.validation.constraints.NotNull
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus

data class UpdateJourneyStatusRequest(
    @field:NotNull(message = "Journey status is required")
    var status: JourneyStatus
)
