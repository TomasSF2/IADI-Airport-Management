package pt.unl.fct.iadi.airportmanagement.frontend.controller.dto

data class OAuthLoginRequest(
    val provider: String,
    val providerId: String,
    val email: String,
    val name: String,
    val preferredUsername: String
)
