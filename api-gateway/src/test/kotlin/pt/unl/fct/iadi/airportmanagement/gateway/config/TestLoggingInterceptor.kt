package pt.unl.fct.iadi.airportmanagement.gateway.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse

class TestLoggingInterceptor {

    private val interceptor = LoggingInterceptor()
    private val request = MockHttpServletRequest()
    private val response = MockHttpServletResponse()

    @Test
    fun `preHandle should return true and log request details`() {
        request.method = "POST"
        request.requestURI = "/airlines"
        request.remoteAddr = "127.0.0.1"

        val result = interceptor
            .preHandle(request, response, Any())

        assertTrue(result)
    }

    @Test
    fun `afterCompletion should execute without error`() {
        response.status = 201

        interceptor
            .afterCompletion(request, response, Any(), null)

        assertEquals(201, response.status)
    }
}