package pt.unl.fct.iadi.airportmanagement.booking.controller.dto

import jakarta.validation.constraints.NotBlank

data class AssignSeatRequest(
    @field:NotBlank(message = "Seat number is required")
    val seatNumber: String
)
