package pt.unl.fct.iadi.airportmanagement.journey.controller.exception

data class ErrorResponse (
    val error: String,
    val message: String?
)