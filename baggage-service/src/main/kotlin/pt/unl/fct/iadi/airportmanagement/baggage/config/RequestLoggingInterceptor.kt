package pt.unl.fct.iadi.airportmanagement.baggage.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Component
class RequestLoggingInterceptor : HandlerInterceptor {
    private val logger = LoggerFactory.getLogger(RequestLoggingInterceptor::class.java)

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any, ex:
        Exception?
    ) {
        val auth = SecurityContextHolder.getContext().authentication
        val principal = if (auth == null || auth.name == "anonymousUser") "anonymous" else auth.name
        val method = request.method
        val uri = request.requestURI
        val status = response.status

        logger.info("[$principal] $method $uri [$status]")
    }
}


