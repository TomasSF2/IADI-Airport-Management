package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class HomeController {

    @GetMapping("/web")
    fun home(model: Model): String {
        return "index"
    }
}