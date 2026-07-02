package pt.unl.fct.iadi.airportmanagement.journey.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.security.core.userdetails.UserDetails
import java.util.Date
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TestJwtService {

    private lateinit var jwtService: JwtService
    private val secret = "v9y\$B&E)H@McQfTjWnZr4u7x!A%D*G-KaNdRgUkXp2s5v8y/B?E(H+MbQeShVmYq"

    @BeforeEach
    fun setup() {
        jwtService = JwtService(secret)
    }

    @Test
    fun `extractUsername should return subject from token`() {
        val token = buildToken(subject = "passenger1")

        assertEquals("passenger1", jwtService.extractUsername(token))
    }

    @Test
    fun `extractRoles should return roles list from token`() {
        val roles = listOf("ROLE_PASSENGER")
        val token = buildToken(subject = "user", roles = roles)

        assertEquals(roles, jwtService.extractRoles(token))
    }

    @Test
    fun `extractRoles should return empty list when no roles claim`() {
        val key = Keys.hmacShaKeyFor(secret.toByteArray())
        val token = Jwts.builder()
            .subject("user")
            .expiration(Date(System.currentTimeMillis() + 3_600_000L))
            .signWith(key)
            .compact()

        assertEquals(emptyList(), jwtService.extractRoles(token))
    }

    @Test
    fun `extractPassengerId should return UUID from string claim`() {
        val passengerId = UUID.randomUUID()
        val token = buildToken(subject = "user", passengerId = passengerId.toString())

        assertEquals(passengerId, jwtService.extractPassengerId(token))
    }

    @Test
    fun `extractPassengerId should return null when passengerId claim is absent`() {
        val token = buildToken(subject = "user")

        assertNull(jwtService.extractPassengerId(token))
    }

    @Test
    fun `extractAirlineIataCode should return code from token`() {
        val token = buildToken(subject = "rep", airlineIataCode = "TP")

        assertEquals("TP", jwtService.extractAirlineIataCode(token))
    }

    @Test
    fun `extractAirlineIataCode should return null when not present`() {
        val token = buildToken(subject = "user")

        assertNull(jwtService.extractAirlineIataCode(token))
    }

    @Test
    fun `isTokenValid should return true for matching username and non-expired token`() {
        val username = "testuser"
        val token = buildToken(subject = username)
        val userDetails = mock<UserDetails>()
        whenever(userDetails.username).thenReturn(username)

        assertTrue(jwtService.isTokenValid(token, userDetails))
    }

    @Test
    fun `isTokenValid should return false for mismatched username`() {
        val token = buildToken(subject = "user1")
        val userDetails = mock<UserDetails>()
        whenever(userDetails.username).thenReturn("user2")

        assertFalse(jwtService.isTokenValid(token, userDetails))
    }

    @Test
    fun `validate should return map with name and roles for valid token`() {
        val passengerId = UUID.randomUUID()
        val token = buildToken(
            subject = "passenger1",
            roles = listOf("ROLE_PASSENGER"),
            passengerId = passengerId.toString()
        )

        val result = jwtService.validate(token)

        assertNotNull(result)
        assertEquals("passenger1", result["name"])
        assertEquals(listOf("ROLE_PASSENGER"), result["roles"])
        assertNotNull(result["passengerId"])
    }

    @Test
    fun `validate should include airlineIataCode in map when present`() {
        val token = buildToken(subject = "rep", airlineIataCode = "TP")

        val result = jwtService.validate(token)

        assertNotNull(result)
        assertEquals("TP", result["airlineIataCode"])
    }

    @Test
    fun `validate should return null for an invalid token`() {
        assertNull(jwtService.validate("this.is.not.a.valid.token"))
    }

    @Test
    fun `validate should return null for a token signed with wrong key`() {
        val otherKey = Keys.hmacShaKeyFor("otherSecretKeyThatIsLongEnoughForHmacSha256!!!".toByteArray())
        val token = Jwts.builder()
            .subject("user")
            .claim("roles", listOf("ROLE_PASSENGER"))
            .expiration(Date(System.currentTimeMillis() + 3_600_000L))
            .signWith(otherKey)
            .compact()

        assertNull(jwtService.validate(token))
    }

    private fun buildToken(
        subject: String,
        roles: List<String> = listOf("ROLE_PASSENGER"),
        passengerId: String? = null,
        airlineIataCode: String? = null,
        expiresInMs: Long = 3_600_000L
    ): String {
        val key = Keys.hmacShaKeyFor(secret.toByteArray())
        val builder = Jwts.builder()
            .subject(subject)
            .claim("roles", roles)
            .expiration(Date(System.currentTimeMillis() + expiresInMs))
            .signWith(key)
        if (passengerId != null) builder.claim("passengerId", passengerId)
        if (airlineIataCode != null) builder.claim("airlineIataCode", airlineIataCode)
        return builder.compact()
    }
}
