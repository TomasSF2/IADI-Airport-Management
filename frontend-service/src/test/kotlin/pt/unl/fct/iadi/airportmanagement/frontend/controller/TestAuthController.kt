package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(AuthController::class)
class TestAuthController {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `GET login should return 200`() {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk)
    }
}
