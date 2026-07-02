package pt.unl.fct.iadi.airportmanagement.user.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.LoginRequest
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.OAuthLoginRequest
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser
import pt.unl.fct.iadi.airportmanagement.user.model.UserRole
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository
import pt.unl.fct.iadi.airportmanagement.user.security.JwtFilter
import pt.unl.fct.iadi.airportmanagement.user.security.JwtService
import java.util.*
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.security.core.Authentication
import org.springframework.security.core.authority.SimpleGrantedAuthority

import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc

@WebMvcTest(AuthController::class)
@AutoConfigureMockMvc(addFilters = false)
class TestAuthController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var jwtService: JwtService

    @MockitoBean
    private lateinit var userRepository: UserRepository

    @MockitoBean
    private lateinit var passengerRepository: pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository

    @MockitoBean
    private lateinit var authenticationManager: AuthenticationManager

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @BeforeEach
    fun setup() {
        whenever(jwtFilter.doFilter(any(), any(), any())).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(args[0] as ServletRequest, args[1] as ServletResponse)
        }
    }

    @Test
    fun `POST login should return token`() {
        val request = LoginRequest("user", "password")
        val auth: Authentication = mock()
        whenever(auth.authorities).thenReturn(listOf(SimpleGrantedAuthority("ROLE_PASSENGER")))
        whenever(authenticationManager.authenticate(any())).thenReturn(auth)

        val user = AppUser("user", "hash", UserRole.ROLE_PASSENGER)
        whenever(userRepository.findById("user")).thenReturn(Optional.of(user))
        whenever(passengerRepository.findByUserUsername("user")).thenReturn(Optional.empty())
        whenever(jwtService.generateToken(any(), any(), anyOrNull(), anyOrNull())).thenReturn("token")

        mockMvc.perform(post("/auth/login")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.token").value("token"))
    }

    @Test
    fun `POST oauth-login should return token for existing user`() {
        val request = OAuthLoginRequest("github", "12345", "test@example.com", "Test User", "testuser")
        val user = AppUser("testuser", "", UserRole.ROLE_PASSENGER, "github", "12345")
        
        whenever(userRepository.findByOauthProviderAndOauthProviderId("github", "12345")).thenReturn(user)
        whenever(passengerRepository.findByUserUsername("testuser")).thenReturn(Optional.empty())
        whenever(jwtService.generateToken(any(), any(), anyOrNull(), anyOrNull())).thenReturn("token")

        mockMvc.perform(post("/auth/oauth2")
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.token").value("token"))
    }
}
