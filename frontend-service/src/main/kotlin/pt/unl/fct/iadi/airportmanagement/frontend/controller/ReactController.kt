package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping

@Controller
class ReactController {

    @GetMapping("/app", "/app/", "/app/{path:[^\\.]*}", "/app/**/{path:[^\\.]*}")
    fun serveApp(): String {
        return "forward:/app/index.html"
    }
}
