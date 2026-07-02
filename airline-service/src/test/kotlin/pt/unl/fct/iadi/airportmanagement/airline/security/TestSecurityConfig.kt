package pt.unl.fct.iadi.airportmanagement.airline.security

import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.AdditionalMatchers.not
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TestSecurityConfig {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var jwtFilter: JwtFilter

    @BeforeEach
    fun setup() {
        `when`(jwtFilter.doFilter(any(), any(), any())).thenAnswer { invocation ->
            val args = invocation.arguments
            (args[2] as FilterChain).doFilter(args[0] as ServletRequest, args[1] as ServletResponse)
        }
    }

    @Test
    fun `Protected endpoints should return 401 when unauthenticated`() {
        mockMvc.perform(get("/airlines/TP/any-other-endpoint"))
            .andExpect(status().isUnauthorized)
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().json("""
            {
                "error":"Unauthorized",
                "message":"Authentication required"
            }
        """)) //
    }
}