package pt.unl.fct.iadi.airportmanagement.flight.controller.exception

data class ErrorResponse (
    val error: String,
    val message: String?
)