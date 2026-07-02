package pt.unl.fct.iadi.airportmanagement.gateway.config

import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.ArgumentMatchers.any
import org.springframework.web.servlet.config.annotation.InterceptorRegistry

class TestWebConfig {

    @Test
    fun `should register LoggingInterceptor`() {
        val webConfig = WebConfig()
        val registry = mock(InterceptorRegistry::class.java)

        webConfig.addInterceptors(registry)

        // Verifies that addInterceptor was called with a LoggingInterceptor
        verify(registry)
            .addInterceptor(any(LoggingInterceptor::class.java))
    }
}