package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.JourneyClient
import java.util.UUID

@Controller
@RequestMapping("/web/journeys")
class PassengerController(
    private val journeyClient: JourneyClient,
) {

    @GetMapping("/my")
    fun myJourneys(model: Model): String {
        val journeys = journeyClient.getMyJourneys()
        model.addAttribute("journeys", journeys)
        return "journeys/list"
    }

    @GetMapping("/{id}")
    fun journeyDetails(
        @PathVariable id: UUID,
        model: Model
    ): String {
        val journey = journeyClient.getJourneyById(id)
        model.addAttribute("journey", journey)
        return "journeys/details"
    }
}
