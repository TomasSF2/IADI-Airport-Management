package pt.unl.fct.iadi.airportmanagement.frontend.controller

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AuthController {

    @GetMapping("/web/login")
    fun login(): String {
        return "auth/login"
    }

    @GetMapping("/auth/oauth2/start")
    fun oauth2Start(
        @RequestParam provider: String,
        @RequestParam origin: String,
        response: HttpServletResponse
    ) {
        val cookie = Cookie("oauth2_redirect_origin", origin)
        cookie.path = "/"
        cookie.isHttpOnly = true
        cookie.maxAge = 300
        response.addCookie(cookie)
        response.sendRedirect("/oauth2/authorization/$provider")
    }
}
