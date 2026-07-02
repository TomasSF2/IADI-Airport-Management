package pt.unl.fct.iadi.airportmanagement.frontend.security

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest
import org.springframework.util.SerializationUtils
import java.util.Base64

class HttpCookieOAuth2AuthorizationRequestRepository : AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    companion object {
        private const val COOKIE_NAME = "oauth2_auth_request"
        private const val COOKIE_EXPIRE_SECONDS = 180
    }

    override fun loadAuthorizationRequest(request: HttpServletRequest): OAuth2AuthorizationRequest? =
        request.cookies?.find { it.name == COOKIE_NAME }?.let { deserialize(it.value) }

    override fun saveAuthorizationRequest(
        authorizationRequest: OAuth2AuthorizationRequest?,
        request: HttpServletRequest,
        response: HttpServletResponse
    ) {
        if (authorizationRequest == null) {
            deleteCookie(request, response)
            return
        }
        val cookie = Cookie(COOKIE_NAME, serialize(authorizationRequest))
        cookie.path = "/"
        cookie.isHttpOnly = true
        cookie.maxAge = COOKIE_EXPIRE_SECONDS
        response.addCookie(cookie)
    }

    override fun removeAuthorizationRequest(
        request: HttpServletRequest,
        response: HttpServletResponse
    ): OAuth2AuthorizationRequest? {
        val saved = loadAuthorizationRequest(request)
        deleteCookie(request, response)
        return saved
    }

    private fun deleteCookie(request: HttpServletRequest, response: HttpServletResponse) {
        if (request.cookies?.any { it.name == COOKIE_NAME } == true) {
            val cookie = Cookie(COOKIE_NAME, "")
            cookie.path = "/"
            cookie.maxAge = 0
            response.addCookie(cookie)
        }
    }

    private fun serialize(obj: Any): String =
        Base64.getUrlEncoder().encodeToString(SerializationUtils.serialize(obj))

    @Suppress("UNCHECKED_CAST")
    private fun deserialize(value: String): OAuth2AuthorizationRequest? =
        runCatching {
            SerializationUtils.deserialize(Base64.getUrlDecoder().decode(value)) as OAuth2AuthorizationRequest
        }.getOrNull()
}
