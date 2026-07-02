package pt.unl.fct.iadi.airportmanagement.baggage.controller.exception

data class ErrorResponse (
    val error: String,
    val message: String?
)