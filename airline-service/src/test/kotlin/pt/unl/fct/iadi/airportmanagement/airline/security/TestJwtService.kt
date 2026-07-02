package pt.unl.fct.iadi.airportmanagement.airline.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.security.core.userdetails.User
import java.util.Date
import kotlin.test.assertEquals

class TestJwtService {

    private lateinit var jwtService: JwtService
    private val secret = "myVerySecretKeyThatIsAtLeast32CharactersLong!!"

    @BeforeEach
    fun setup() {
        jwtService = JwtService()
        jwtService.secret = secret
        jwtService.expiration = 3600000
    }

    private fun generateTestToken(subject: String, roles: List<String>, expired: Boolean = false): String {
        val key = Keys.hmacShaKeyFor(secret.toByteArray())
        val exp = if (expired) Date(System.currentTimeMillis() - 1000) else Date(System.currentTimeMillis() + 3600000)

        return Jwts.builder()
            .subject(subject)
            .claim("roles", roles)
            .issuedAt(Date())
            .expiration(exp)
            .signWith(key)
            .compact()
    }

    @Test
    fun `should extract username correctly`() {
        val token = generateTestToken("airline_user", listOf("ROLE_USER"))
        val username = jwtService.extractUsername(token)

        assertEquals("airline_user", username)
    }

    @Test
    fun `should extract roles correctly`() {
        val roles = listOf("ROLE_AIRLINE", "ROLE_ADMIN")
        val token = generateTestToken("user", roles)
        val extractedRoles = jwtService.extractRoles(token)

        assertEquals(roles, extractedRoles)
    }

    @Test
    fun `isTokenValid should return true for matching user and non-expired token`() {
        val username = "testUser"
        val token = generateTestToken(username, listOf("ROLE_USER"))
        val userDetails = User.withUsername(username).password("pass").authorities("ROLE_USER").build()

        assertTrue(jwtService.isTokenValid(token, userDetails))
    }

    @Test
    fun `isTokenValid should return false if username does not match`() {
        val token = generateTestToken("otherUser", listOf("ROLE_USER"))
        val userDetails = User.withUsername("testUser").password("pass").authorities("ROLE_USER").build()

        assertFalse(jwtService.isTokenValid(token, userDetails))
    }
}