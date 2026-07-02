package pt.unl.fct.iadi.airportmanagement.user.controller

import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.LoginRequest
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.LoginResponse
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.OAuthLoginRequest
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser
import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import pt.unl.fct.iadi.airportmanagement.user.model.UserRole
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository
import pt.unl.fct.iadi.airportmanagement.user.security.JwtService

import pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository

@RestController
@RequestMapping("/auth")
class AuthController(
    private val jwtService: JwtService,
    private val userRepository: UserRepository,
    private val passengerRepository: PassengerRepository,
    private val authenticationManager: AuthenticationManager
) : AuthAPI {

    override fun login(@RequestBody request: LoginRequest): LoginResponse {
        val auth = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.username, request.password)
        )

        val user = userRepository.findById(request.username)
            .orElseThrow { RuntimeException("User not found") }

        val roles = auth.authorities.map { it.authority }

        val passenger = passengerRepository.findByUserUsername(user.username).orElse(null)
        val passengerId = passenger?.id?.toString()
        
        val token = jwtService.generateToken(user.username, roles, passengerId, user.airlineIataCode)
        return LoginResponse(token)
    }

    override fun oauthLogin(@RequestBody request: OAuthLoginRequest): LoginResponse {
        val user = userRepository.findByOauthProviderAndOauthProviderId(
            request.provider, request.providerId
        ) ?: createOAuthPassenger(request)

        val roles = listOf(user.role.name)
        val passenger = passengerRepository.findByUserUsername(user.username).orElse(null)
        val passengerId = passenger?.id?.toString()

        val token = jwtService.generateToken(user.username, roles, passengerId, null)
        return LoginResponse(token)
    }

    private fun createOAuthPassenger(request: OAuthLoginRequest): AppUser {
        val username = resolveUniqueUsername(
            request.preferredUsername.ifBlank {
                "${request.provider}_${request.providerId}"
            }
        )
        
        val user = AppUser(
            username = username,
            passwordHash = "",
            role = UserRole.ROLE_PASSENGER,
            oauthProvider = request.provider,
            oauthProviderId = request.providerId
        )
        val savedUser = userRepository.save(user)

        val passenger = Passenger(
            name = request.name,
            email = request.email,
            user = savedUser
        )
        passengerRepository.save(passenger)

        return savedUser
    }

    private fun resolveUniqueUsername(base: String): String {
        if (!userRepository.existsById(base)) return base
        var counter = 2

        while (userRepository.existsById("${base}_$counter")) counter++
        return "${base}_$counter"
    }
}