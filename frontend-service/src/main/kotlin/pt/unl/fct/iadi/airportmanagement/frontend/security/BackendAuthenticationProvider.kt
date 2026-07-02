package pt.unl.fct.iadi.airportmanagement.frontend.security

import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.airportmanagement.frontend.client.AuthClient
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.LoginRequest

@Component
class BackendAuthenticationProvider(
    private val authClient: AuthClient
) : AuthenticationProvider {

    override fun authenticate(authentication: Authentication): Authentication {
        val username = authentication.name
        val password = authentication.credentials.toString()

        try {
            val response = authClient.login(LoginRequest(username, password))
            val token = response.token
            // Using token as principal so it's not cleared by Spring Security
            return UsernamePasswordAuthenticationToken(token, null, emptyList())
        } catch (e: Exception) {
            throw BadCredentialsException("Invalid username or password", e)
        }
    }

    override fun supports(authentication: Class<*>): Boolean {
        return UsernamePasswordAuthenticationToken::class.java.isAssignableFrom(authentication)
    }
}
