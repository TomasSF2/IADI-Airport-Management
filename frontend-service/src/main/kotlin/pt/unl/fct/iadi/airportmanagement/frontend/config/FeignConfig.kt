package pt.unl.fct.iadi.airportmanagement.frontend.config

import feign.RequestInterceptor
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes

@Configuration
class FeignConfig {

    @Value("\${api.key}")
    private lateinit var apiKey: String

    @Bean
    fun requestInterceptor(): RequestInterceptor {
        return RequestInterceptor { template ->
            template.header("X-Api-Key", apiKey)

            val requestAttributes = RequestContextHolder.getRequestAttributes()

            if (requestAttributes is ServletRequestAttributes) {
                val request = requestAttributes.request
                val jwtCookie = request
                    .cookies?.find { it.name == "JWT-TOKEN" }

                if (jwtCookie != null) {
                    template
                        .header("Authorization", "Bearer ${jwtCookie.value}")
                }
            }
        }
    }
}