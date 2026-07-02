package pt.unl.fct.iadi.airportmanagement.frontend.security

import jakarta.servlet.http.HttpServletRequest
import org.springframework.security.web.authentication.WebAuthenticationDetails

class CustomWebAuthenticationDetails(
    request: HttpServletRequest,
    val username: String,
    val airlineIataCode: String?
) : WebAuthenticationDetails(request)