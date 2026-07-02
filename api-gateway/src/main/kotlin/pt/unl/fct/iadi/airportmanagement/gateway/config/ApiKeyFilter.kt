package pt.unl.fct.iadi.airportmanagement.gateway.config

import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class ApiKeyFilter : Filter {
    private val log = LoggerFactory.getLogger(ApiKeyFilter::class.java)

    @Value("\${api.key}")
    lateinit var validApiKey: String

    override fun doFilter(request: ServletRequest, response: ServletResponse, chain: FilterChain) {
        val httpRequest = request as HttpServletRequest
        val httpResponse = response as HttpServletResponse

        val path = httpRequest.requestURI
        val apiKey = httpRequest.getHeader("X-Api-Key")
        val authHeader = httpRequest.getHeader("Authorization")

        val isPublicEndpoint = path.endsWith("/auth/login") || path.endsWith("/auth/oauth2") || path.startsWith("/web")
        val isOptionsRequest = httpRequest.method == "OPTIONS"
        val hasValidApiKey = apiKey == validApiKey
        val hasBearerToken = authHeader?.startsWith("Bearer ") == true

        if (isPublicEndpoint || isOptionsRequest || hasValidApiKey || hasBearerToken) {
            chain.doFilter(request, response)
        } else {
            log.warn("Blocked request with invalid or missing credentials: ${httpRequest.method} ${httpRequest.requestURI}")
            httpResponse.status = HttpServletResponse.SC_UNAUTHORIZED
            httpResponse.writer.write("Invalid or missing X-Api-Key or Authorization header")
        }
    }
}
