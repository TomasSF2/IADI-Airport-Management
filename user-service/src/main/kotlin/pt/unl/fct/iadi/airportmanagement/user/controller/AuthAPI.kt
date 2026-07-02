package pt.unl.fct.iadi.airportmanagement.user.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.LoginRequest
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.LoginResponse
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.OAuthLoginRequest

@Tag(name = "Authentication", description = "User authentication and token management API")
interface AuthAPI {

    @Operation(summary = "Login and obtain JWT token")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Authentication successful"),
        ApiResponse(responseCode = "401", description = "Invalid credentials")
    )
    @RequestMapping(value = ["/login"], produces = ["application/json"], method = [RequestMethod.POST])
    fun login(@RequestBody request: LoginRequest): LoginResponse

    @Operation(summary = "OAuth2 login — find or create a passenger account and return a JWT")
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Authentication successful"),
        ApiResponse(responseCode = "400", description = "Invalid OAuth2 payload")
    )
    @RequestMapping(value = ["/oauth2"], produces = ["application/json"], method = [RequestMethod.POST])
    fun oauthLogin(@RequestBody request: OAuthLoginRequest): LoginResponse
}
