package pt.unl.fct.iadi.airportmanagement.flight.controller.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class IntermediateStopDTO(
    @field:NotBlank(message = "Stop airport code is required")
    val airportCode: String,

    @field:NotNull(message = "Stop order is required")
    var stopOrder: Int
)