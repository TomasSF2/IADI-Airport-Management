package pt.unl.fct.iadi.airportmanagement.user.security

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

class TestJwtFilter {

    private lateinit var jwtService: JwtService
    private lateinit var userDetailsService: UserDetailsService
    private lateinit var jwtFilter: JwtFilter
    private lateinit var request: HttpServletRequest
    private lateinit var response: HttpServletResponse
    private lateinit var filterChain: FilterChain

    @BeforeEach
    fun setup() {
        jwtService = mock()
        jwtFilter = JwtFilter(jwtService)
        request = mock()
        response = mock()
        filterChain = mock()
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `should authenticate when valid token is provided`() {
        val token = "valid-token"
        val username = "testuser"

        whenever(request.getHeader("Authorization")).thenReturn("Bearer $token")
        whenever(jwtService.extractUsername(token)).thenReturn(username)
        whenever(jwtService.extractRoles(token)).thenReturn(listOf("ROLE_USER"))

        jwtFilter.doFilter(request, response, filterChain)

        assert(SecurityContextHolder.getContext().authentication != null)
        verify(filterChain).doFilter(request, response)
    }

    @Test
    fun `should not authenticate when no token is provided`() {
        whenever(request.getHeader("Authorization")).thenReturn(null)

        jwtFilter.doFilter(request, response, filterChain)

        assert(SecurityContextHolder.getContext().authentication == null)
        verify(filterChain).doFilter(request, response)
    }

    @Test
    fun `should not authenticate when invalid token is provided`() {
        val token = "invalid-token"

        whenever(request.getHeader("Authorization")).thenReturn("Bearer $token")
        whenever(jwtService.extractUsername(token)).thenThrow(RuntimeException("Invalid token"))

        jwtFilter.doFilter(request, response, filterChain)

        assert(SecurityContextHolder.getContext().authentication == null)
        verify(filterChain).doFilter(request, response)
    }
}
