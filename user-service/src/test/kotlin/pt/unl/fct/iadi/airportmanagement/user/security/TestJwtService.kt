package pt.unl.fct.iadi.airportmanagement.user.security

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.security.core.userdetails.UserDetails
import java.util.*

class TestJwtService {

    private lateinit var jwtService: JwtService
    private val secret = "v9y\$B&E)H@McQfTjWnZr4u7x!A%D*G-KaNdRgUkXp2s5v8y/B?E(H+MbQeShVmYq"

    @BeforeEach
    fun setup() {
        jwtService = JwtService(secret)
    }

    @Test
    fun `should generate and validate token`() {
        val username = "testuser"
        val roles = listOf("ROLE_USER")
        val passengerId = UUID.randomUUID().toString()
        val airlineIataCode = "TP"

        val token = jwtService.generateToken(username, roles, passengerId, airlineIataCode)
        assertNotNull(token)

        val userDetails: UserDetails = mock()
        whenever(userDetails.username).thenReturn(username)

        assertTrue(jwtService.isTokenValid(token, userDetails))
        assertEquals(username, jwtService.extractUsername(token))
        assertEquals(roles, jwtService.extractRoles(token))
        assertEquals(airlineIataCode, jwtService.extractAirlineIataCode(token))
        assertEquals(UUID.fromString(passengerId), jwtService.extractPassengerId(token))
    }

    @Test
    fun `should validate token correctly`() {
        val username = "testuser"
        val roles = listOf("ROLE_USER")
        val token = jwtService.generateToken(username, roles, null, null)

        val validation = jwtService.validate(token)
        assertNotNull(validation)
        assertEquals(username, validation!!["name"])
        assertEquals(roles, validation["roles"])
    }

    @Test
    fun `should return null for invalid token`() {
        assertNull(jwtService.validate("invalid-token"))
    }

    @Test
    fun `extractPassengerId should handle string and UUID claims`() {
        val username = "testuser"
        val roles = listOf("ROLE_USER")
        val passengerId = UUID.randomUUID().toString()
        
        val token = jwtService.generateToken(username, roles, passengerId)
        assertEquals(UUID.fromString(passengerId), jwtService.extractPassengerId(token))
    }
}
