package pt.unl.fct.iadi.airportmanagement.booking.config

import feign.RequestInterceptor
import jakarta.servlet.http.HttpServletRequest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Configuration
class FeignAuthConfig {

    @Bean
    fun authorizationHeaderForwarder(): RequestInterceptor {
        return RequestInterceptor { template ->
            val attributes = RequestContextHolder.getRequestAttributes() as? ServletRequestAttributes
            val request: HttpServletRequest? = attributes?.request

            val authorizationHeader = request?.getHeader("Authorization")

            if (!authorizationHeader.isNullOrBlank()) {
                template.header("Authorization", authorizationHeader)
            }
        }
    }
}