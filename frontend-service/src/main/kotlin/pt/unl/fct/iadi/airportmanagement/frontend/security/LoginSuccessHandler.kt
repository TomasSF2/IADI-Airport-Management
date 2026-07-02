package pt.unl.fct.iadi.airportmanagement.frontend.security

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component

@Component
class LoginSuccessHandler : SimpleUrlAuthenticationSuccessHandler() {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val token = authentication.principal as String
        val cookie = Cookie("JWT-TOKEN", token)
        cookie.isHttpOnly = true
        cookie.path = "/"
        cookie.maxAge = 3600 // 1 hour
        response.addCookie(cookie)

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, "/")
    }
}
