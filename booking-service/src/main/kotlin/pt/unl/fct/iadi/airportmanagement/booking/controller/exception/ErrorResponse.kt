package pt.unl.fct.iadi.airportmanagement.booking.controller.exception

data class ErrorResponse (
    val error: String,
    val message: String?
)