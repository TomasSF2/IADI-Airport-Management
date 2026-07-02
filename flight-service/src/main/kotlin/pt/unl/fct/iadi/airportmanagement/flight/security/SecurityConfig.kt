package pt.unl.fct.iadi.airportmanagement.flight.security

import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig(
    private val jwtFilter: JwtFilter,
) {

    @Bean
    @Order(1)
    fun internalApiSecurityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .securityMatcher("/api/**")
            .csrf { it.disable() }
            .addFilterBefore(
                jwtFilter, UsernamePasswordAuthenticationFilter::class.java
            )
            .authorizeHttpRequests {
                it.anyRequest().authenticated()
            }
            .exceptionHandling {
                it.authenticationEntryPoint { _, res, _ ->
                    res.status = HttpServletResponse.SC_UNAUTHORIZED
                    res.contentType = MediaType.APPLICATION_JSON_VALUE
                    res.writer.write("""{"error":"Unauthorized"}""")
                }
                it.accessDeniedHandler { _, res, _ ->
                    res.status = HttpServletResponse.SC_FORBIDDEN
                    res.contentType = MediaType.APPLICATION_JSON_VALUE
                    res.writer.write("""{"error":"Forbidden"}""")
                }
            }
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
        return http.build()
    }

    @Bean
    @Order(2)
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .securityContext {
                it.securityContextRepository(RequestAttributeSecurityContextRepository())
            }
            .csrf { it.disable() }
            .addFilterBefore(
                jwtFilter, UsernamePasswordAuthenticationFilter::class.java
            )
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/h2-console/**").permitAll()
                    .requestMatchers(HttpMethod.GET, "/flights/search", "/flights", "/flights/*").permitAll()
                    .requestMatchers(HttpMethod.POST, "/flights").hasAnyRole("AIRLINE_REPRESENTATIVE")
                    .requestMatchers(HttpMethod.PATCH, "/flights/*").hasRole("AIRPORT_ADMIN")

                    .requestMatchers(HttpMethod.GET, "/flights/airports").permitAll()
                    .requestMatchers(HttpMethod.GET, "/flights/amenities").hasAnyRole("AIRLINE_REPRESENTATIVE")
                    .anyRequest().authenticated()
            }
            .exceptionHandling {
                it.authenticationEntryPoint { _, res, _ ->
                    res.status = HttpServletResponse.SC_UNAUTHORIZED
                    res.contentType = MediaType.APPLICATION_JSON_VALUE
                    res.writer.write("""
                        {
                            "error":"Unauthorized",
                            "message":"Authentication required"
                        }""".trimIndent())
                }
                it.accessDeniedHandler { _, response, _ ->
                    response.status = HttpServletResponse.SC_FORBIDDEN
                    response.contentType = MediaType.APPLICATION_JSON_VALUE
                    response.writer.write("""
                        {
                            "error":"Forbidden",
                            "message":"Access denied"
                        }""".trimIndent())
                }
            }
        return http.build()
    }
}
