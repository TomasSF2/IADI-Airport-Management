package pt.unl.fct.iadi.airportmanagement.gateway.config

import jakarta.servlet.FilterChain
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

class TestApiKeyFilter {

    private lateinit var filter: ApiKeyFilter
    private lateinit var request: MockHttpServletRequest
    private lateinit var response: MockHttpServletResponse
    private lateinit var chain: FilterChain
    private val testApiKey = "secret-123"

    @BeforeEach
    fun setup() {
        filter = ApiKeyFilter()
        filter.validApiKey = testApiKey
        request = MockHttpServletRequest()
        response = MockHttpServletResponse()
        chain = mock(FilterChain::class.java)
    }

    @Test
    fun `should allow request when X-Api-Key is valid`() {
        request.addHeader("X-Api-Key", testApiKey)

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        assertEquals(200, response.status)
    }

    @Test
    fun `should block request when X-Api-Key is invalid`() {
        request.addHeader("X-Api-Key", "wrong-key")

        filter.doFilter(request, response, chain)

        verify(chain, never()).doFilter(any(), any())
        assertEquals(401, response.status)
        assertEquals("Invalid or missing X-Api-Key or Authorization header", response.contentAsString)
    }

    @Test
    fun `should block request when X-Api-Key is missing`() {
        // No header added
        filter.doFilter(request, response, chain)

        verify(chain, never()).doFilter(any(), any())
        assertEquals(401, response.status)
        assertEquals("Invalid or missing X-Api-Key or Authorization header", response.contentAsString)
    }

    @Test
    fun `should allow login request without any header`() {
        request.requestURI = "/auth/login"

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        assertEquals(200, response.status)
    }

    @Test
    fun `should allow oauth2 request without any header`() {
        request.requestURI = "/auth/oauth2"

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        assertEquals(200, response.status)
    }

    @Test
    fun `should allow web request without any header`() {
        request.requestURI = "/web/login"

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        assertEquals(200, response.status)
    }

    @Test
    fun `should allow request with valid Bearer token`() {
        request.requestURI = "/flights"
        request.addHeader("Authorization", "Bearer some-token")

        filter.doFilter(request, response, chain)

        verify(chain).doFilter(request, response)
        assertEquals(200, response.status)
    }

    @Test
    fun `should block request with invalid Authorization header`() {
        request.requestURI = "/flights"
        request.addHeader("Authorization", "Basic some-creds")

        filter.doFilter(request, response, chain)

        verify(chain, never()).doFilter(any(), any())
        assertEquals(401, response.status)
    }
}