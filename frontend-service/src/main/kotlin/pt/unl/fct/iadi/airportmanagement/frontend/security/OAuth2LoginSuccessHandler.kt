package pt.unl.fct.iadi.airportmanagement.frontend.security

import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler
import org.springframework.stereotype.Component
import pt.unl.fct.iadi.airportmanagement.frontend.client.AuthClient
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.OAuthLoginRequest

@Component
class OAuth2LoginSuccessHandler(
    private val authClient: AuthClient
) : SimpleUrlAuthenticationSuccessHandler() {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val oauthToken = authentication as OAuth2AuthenticationToken
        val oauthUser = oauthToken.principal
        val provider = oauthToken.authorizedClientRegistrationId

        // GitHub uses "id" (integer), Google uses "sub" (string)
        val providerId = oauthUser.getAttribute<Any>("id")?.toString()
            ?: oauthUser.getAttribute<String>("sub")
            ?: throw IllegalStateException("No provider ID found in OAuth2 user attributes")

        val email = oauthUser.getAttribute<String>("email") ?: "$providerId@$provider.oauth"
        val name = oauthUser.getAttribute<String>("name")
            ?: oauthUser.getAttribute<String>("login")
            ?: email

        // GitHub → use their GitHub username; Google → use the part before @
        val preferredUsername = when (provider) {
            "github" -> oauthUser.getAttribute<String>("login") ?: "github_$providerId"
            "google" -> email.substringBefore("@")
            else -> "${provider}_$providerId"
        }

        val loginResponse = authClient.oauthLogin(
            OAuthLoginRequest(
                provider = provider,
                providerId = providerId,
                email = email,
                name = name,
                preferredUsername = preferredUsername
            )
        )

        val cookie = Cookie("JWT-TOKEN", loginResponse.token)
        cookie.isHttpOnly = true
        cookie.path = "/"
        cookie.maxAge = 3600
        response.addCookie(cookie)

        val origin = request.cookies?.find { it.name == "oauth2_redirect_origin" }?.value
        val redirectUrl = if (origin != null) "$origin/app/login?token=${loginResponse.token}" else "/"

        if (origin != null) {
            val clearCookie = Cookie("oauth2_redirect_origin", "")
            clearCookie.path = "/"
            clearCookie.maxAge = 0
            response.addCookie(clearCookie)
        }

        clearAuthenticationAttributes(request)
        redirectStrategy.sendRedirect(request, response, redirectUrl)
    }
}
