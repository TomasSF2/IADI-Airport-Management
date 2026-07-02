package pt.unl.fct.iadi.airportmanagement.airline.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.verify
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder

class TestJwtFilter {

    private lateinit var jwtService: JwtService
    private lateinit var jwtFilter: JwtFilter
    private lateinit var request: HttpServletRequest
    private lateinit var response: HttpServletResponse
    private lateinit var filterChain: FilterChain

    @BeforeEach
    fun setup() {
        jwtService = mock(JwtService::class.java)
        jwtFilter = JwtFilter(jwtService)
        request = mock(HttpServletRequest::class.java)
        response = mock(HttpServletResponse::class.java)
        filterChain = mock(FilterChain::class.java)
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `should proceed when no authorization header is present`() {
        `when`(request.getHeader("Authorization")).thenReturn(null)

        jwtFilter.doFilter(request, response, filterChain)

        verify(filterChain).doFilter(request, response)
        assert(SecurityContextHolder.getContext().authentication == null)
    }

    @Test
    fun `should proceed when header does not start with Bearer`() {
        `when`(request.getHeader("Authorization")).thenReturn("Basic 12345")

        jwtFilter.doFilter(request, response, filterChain)

        verify(filterChain).doFilter(request, response)
        assert(SecurityContextHolder.getContext().authentication == null)
    }

    @Test
    fun `should set authentication in SecurityContext for valid token`() {
        val token = "valid.jwt.token"
        val username = "testUser"
        val roles = listOf("ROLE_USER", "ROLE_ADMIN")

        `when`(request.getHeader("Authorization")).thenReturn("Bearer $token")
        `when`(jwtService.extractUsername(token)).thenReturn(username)
        `when`(jwtService.extractRoles(token)).thenReturn(roles)

        jwtFilter.doFilter(request, response, filterChain)

        val auth = SecurityContextHolder.getContext().authentication
        assert(auth is UsernamePasswordAuthenticationToken)
        assert(auth?.name == username)
        assert(auth?.authorities?.contains(SimpleGrantedAuthority("ROLE_USER")) == true)
        assert(auth?.authorities?.contains(SimpleGrantedAuthority("ROLE_ADMIN")) == true)
        verify(filterChain).doFilter(request, response)
    }

    @Test
    fun `should not set authentication if extraction fails`() {
        val token = "invalid.token"
        `when`(request.getHeader("Authorization")).thenReturn("Bearer $token")
        `when`(jwtService.extractUsername(token)).thenThrow(RuntimeException("Invalid token"))

        jwtFilter.doFilter(request, response, filterChain)

        assert(SecurityContextHolder.getContext().authentication == null)
        verify(filterChain).doFilter(request, response)
    }
}