package pt.unl.fct.iadi.airportmanagement.airline.controller.exception

data class ErrorResponse (
    val error: String,
    val message: String?
)