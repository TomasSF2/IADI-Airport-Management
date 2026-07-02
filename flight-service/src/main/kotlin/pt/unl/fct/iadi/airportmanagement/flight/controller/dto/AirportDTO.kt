package pt.unl.fct.iadi.airportmanagement.flight.controller.dto

import pt.unl.fct.iadi.airportmanagement.flight.model.Airport

data class AirportDTO (
    val code: String,
    val name: String,
    val city: String,
    val country: String
)

fun Airport.toDTO(): AirportDTO {
    return AirportDTO(
        code = code,
        name = name,
        city = city,
        country = country
    )
}