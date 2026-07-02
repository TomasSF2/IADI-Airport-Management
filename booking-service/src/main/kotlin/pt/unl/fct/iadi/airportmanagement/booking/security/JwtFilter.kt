    package pt.unl.fct.iadi.airportmanagement.booking.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

    @Component
class JwtFilter(private val jwtService: JwtService) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader = request.getHeader("Authorization")
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val jwt = authHeader.substring(7)
        val username = try {
            jwtService.extractUsername(jwt)
        } catch (e: Exception) {
            null
        }

        if (username != null && SecurityContextHolder.getContext().authentication == null) {
            val roles = jwtService.extractRoles(jwt)
            val airlineIataCode = jwtService.extractAirlineIataCode(jwt)
            val passengerId = jwtService.extractPassengerId(jwt)
            val authorities = roles.map { SimpleGrantedAuthority(it) }

            val principal = BookingPrincipal(
                username = username,
                passengerId = passengerId,
                airlineIataCode = airlineIataCode,
                roles = roles
            )

            val authToken = UsernamePasswordAuthenticationToken(
                principal,
                null,
                authorities
            )
            
            authToken.details = WebAuthenticationDetailsSource().buildDetails(request)
            
            SecurityContextHolder.getContext().authentication = authToken
        }
        filterChain.doFilter(request, response)
    }
}

data class BookingPrincipal(
    val username: String,
    val passengerId: UUID?,
    val airlineIataCode: String?,
    val roles: List<String>
)
