package pt.unl.fct.iadi.airportmanagement.user.controller.exception

data class ErrorResponse(
    val error: String,
    val message: String?
)