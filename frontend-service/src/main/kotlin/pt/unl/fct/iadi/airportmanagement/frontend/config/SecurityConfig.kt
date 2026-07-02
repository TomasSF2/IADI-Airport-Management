package pt.unl.fct.iadi.airportmanagement.frontend.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.security.web.context.RequestAttributeSecurityContextRepository
import pt.unl.fct.iadi.airportmanagement.frontend.security.HttpCookieOAuth2AuthorizationRequestRepository
import pt.unl.fct.iadi.airportmanagement.frontend.security.JwtCookieFilter
import pt.unl.fct.iadi.airportmanagement.frontend.security.LoginSuccessHandler
import pt.unl.fct.iadi.airportmanagement.frontend.security.OAuth2LoginSuccessHandler

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val loginSuccessHandler: LoginSuccessHandler,
    private val jwtCookieFilter: JwtCookieFilter,
    private val oauth2LoginSuccessHandler: OAuth2LoginSuccessHandler
) {

    @Bean
    fun cookieAuthorizationRequestRepository(): HttpCookieOAuth2AuthorizationRequestRepository =
        HttpCookieOAuth2AuthorizationRequestRepository()

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .securityContext {
                it.securityContextRepository(RequestAttributeSecurityContextRepository())
            }
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/web/login", "/auth/oauth2/start", "/error", "/css/**", "/js/**", "/images/**").permitAll()
                    .requestMatchers("/app/**").permitAll()
                    .requestMatchers(HttpMethod.GET,"/web", "/web/flights/search", "/web/flights").permitAll()
                    .requestMatchers(HttpMethod.POST, "/web/flights/create").hasRole("AIRLINE_REPRESENTATIVE")

                    .requestMatchers(HttpMethod.GET,"/web/bookings/my", "/web/bookings/*", "/web/bookings/create").hasRole("PASSENGER")
                    .requestMatchers(HttpMethod.POST,"/web/bookings").hasRole("PASSENGER")
                    .requestMatchers(HttpMethod.DELETE,"/web/bookings/*").hasRole("PASSENGER")

                    .requestMatchers(HttpMethod.GET, "/web/checkin", "/web/checkin/passengers", "/web/checkin/passengers/*").hasAnyRole("AIRPORT_ADMIN", "CHECKIN_AGENT")
                    .requestMatchers(HttpMethod.GET, "/web/checkin/bookings", "/web/checkin/bookings/*").hasAnyRole("AIRPORT_ADMIN", "CHECKIN_AGENT")
                    .requestMatchers(HttpMethod.POST, "/web/bookings/{bookingId}/assign-seat").hasAnyRole("AIRPORT_ADMIN", "CHECKIN_AGENT")

                    .requestMatchers(HttpMethod.GET, "/web/admin/flights", "/web/admin/flights/*/update").hasAnyRole("AIRPORT_ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/web/admin/flights/*").hasAnyRole("AIRPORT_ADMIN")

                    .anyRequest().authenticated()
            }
            .formLogin { form ->
                form
                    .loginPage("/web/login")
                    .successHandler(loginSuccessHandler)
                    .permitAll()
            }
            .oauth2Login { oauth2 ->
                oauth2
                    .loginPage("/web/login")
                    .authorizationEndpoint { endpoint ->
                        endpoint.authorizationRequestRepository(cookieAuthorizationRequestRepository())
                    }
                    .successHandler(oauth2LoginSuccessHandler)
            }
            .logout { logout ->
                logout
                    .logoutUrl("/web/logout")
                    .logoutSuccessUrl("/web/login?logout")
                    .deleteCookies("JWT-TOKEN")
                    .invalidateHttpSession(true)
                    .permitAll()
            }
            .addFilterBefore(jwtCookieFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
