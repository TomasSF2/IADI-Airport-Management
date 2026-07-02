package pt.unl.fct.iadi.airportmanagement.frontend.controller.dto

import jakarta.validation.constraints.NotBlank

data class SearchFlightRequest(
    @field:NotBlank(message = "Must select an origin airport")
    var origin: String? = "",

    @field:NotBlank(message = "Must select a destination airport")
    var destination: String? = "",

    @field:NotBlank(message = "Must select a travel date")
    var date: String? = ""
)
