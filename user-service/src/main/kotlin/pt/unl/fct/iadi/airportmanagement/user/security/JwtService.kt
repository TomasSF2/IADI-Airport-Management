package pt.unl.fct.iadi.airportmanagement.user.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.util.*
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${jwt.secret}"
) secret: String) {

    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())
    private var expiration: Long = 3_600_000L

    fun extractUsername(token: String): String {
        return extractAllClaims(token).subject
    }

    fun extractRoles(token: String): List<String> {
        val claims = extractAllClaims(token)
        @Suppress("UNCHECKED_CAST")
        return claims["roles"] as? List<String> ?: emptyList()
    }

    fun extractAirlineIataCode(token: String): String? {
        val claims = extractAllClaims(token)
        return claims["airlineIataCode"] as? String
    }

    fun extractPassengerId(token: String): UUID? {
        val claims = extractAllClaims(token)

        return when (val rawPassengerId = claims["passengerId"]) {
            is UUID -> rawPassengerId
            is String -> runCatching { UUID.fromString(rawPassengerId) }.getOrNull()
            else -> null
        }
    }

    private fun extractAllClaims(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    }

    fun isTokenValid(token: String, userDetails: UserDetails): Boolean {
        val username = extractUsername(token)
        return (username == userDetails.username) && !isTokenExpired(token)
    }

    private fun isTokenExpired(token: String): Boolean {
        return extractAllClaims(token).expiration.before(Date())
    }

    fun generateToken(username: String, roles: List<String>, passengerId : String?, airlineIataCode: String? = null): String {
        val builder = Jwts
            .builder()
            .subject(username)
            .claim("roles", roles)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + expiration))
            .signWith(key)

        if(passengerId != null){
            builder.claim("passengerId", passengerId)
        }
        if (airlineIataCode != null) {
            builder.claim("airlineIataCode", airlineIataCode)
        }
        
        return builder.compact()
    }

    fun validate(token: String): Map<String, Any>? =
        runCatching {
            val claims: Claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
            @Suppress("UNCHECKED_CAST")
            val map = mutableMapOf("name" to claims.subject, "roles" to claims["roles"] as List<String>)
            claims["airlineIataCode"]?.let { map["airlineIataCode"] = it }
            map
        }.getOrNull()
}
