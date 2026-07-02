package pt.unl.fct.iadi.airportmanagement.frontend.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import javax.crypto.SecretKey

@Component
class JwtCookieFilter(
    @Value("\${jwt.secret}") private val secret: String
) : OncePerRequestFilter() {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val cookies = request.cookies
        val jwtToken = cookies?.find { it.name == "JWT-TOKEN" }?.value

        if (jwtToken != null) {
            try {
                val claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(jwtToken)
                    .payload

                val username = claims.subject
                val roles = claims["roles"] as? List<String> ?: emptyList()
                val authorities = roles.map { SimpleGrantedAuthority(it) }
                val airlineIataCode = claims["airlineIataCode"] as? String
                val passengerId = claims["passengerId"] as? String

                val principal = FrontendPrincipal(
                    username = username,
                    roles = roles,
                    airlineIataCode = airlineIataCode,
                    passengerId = if (passengerId != null) java.util.UUID.fromString(passengerId) else null
                )
                
                val auth = UsernamePasswordAuthenticationToken(principal, null, authorities)
                auth.details = CustomWebAuthenticationDetails(request, username, airlineIataCode)
                
                SecurityContextHolder.getContext().authentication = auth
            } catch (e: Exception) {
                SecurityContextHolder.clearContext()
            }
        }

        filterChain.doFilter(request, response)
    }
}

data class FrontendPrincipal(
    val username: String,
    val roles: List<String>,
    val airlineIataCode: String?,
    val passengerId: java.util.UUID?
) : java.security.Principal {
    override fun getName(): String = username
}


