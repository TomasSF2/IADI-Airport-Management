package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.LoginRequest
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.LoginResponse
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.OAuthLoginRequest

@FeignClient(name = "auth-client", url = "\${api.gateway.url}")
interface AuthClient {

    @PostMapping("/auth/login")
    fun login(@RequestBody request: LoginRequest): LoginResponse

    @PostMapping("/auth/oauth2")
    fun oauthLogin(@RequestBody request: OAuthLoginRequest): LoginResponse
}
