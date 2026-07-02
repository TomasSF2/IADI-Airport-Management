package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import java.util.UUID

@Controller
@RequestMapping("/web/admin")
class AdminController(
    private val flightClient: FlightClient,
) {

    @GetMapping("/flights")
    fun manageFlights(model: Model): String {
        val flights = flightClient.getAllFlights(
            origin = null,
            destination = null,
            travelDate = null
        )

        model.addAttribute("flights", flights)
        model.addAttribute("adminMode", true)

        return "flights/list" // Reuse flight list with admin actions
    }

    @GetMapping("/flights/{id}/update")
    fun updateFlightForm(
        @PathVariable id: String,
        model: Model,
    ): String {
        val flight = flightClient.getFlightById(UUID.fromString(id))

        model.addAttribute("flight", flight)
        return "flights/update"
    }

    @PatchMapping("/flights/{id}")
    fun updateFlightStatus(
        @PathVariable id: String,
        @RequestParam status: String
    ): String {
        val flightId = UUID.fromString(id)

        flightClient.updateFlightStatus(flightId, status)

        return "redirect:/web/admin/flights"
    }

    @GetMapping("/checkin")
    fun checkinDashboard(model: Model): String {
        return "redirect:/web/checkin"
    }
}
