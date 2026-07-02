package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.UserClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.AssignSeatRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BookingStatus
import java.util.UUID

@Controller
@RequestMapping("/web/checkin")
class CheckinController(
    private val userClient: UserClient,
    private val bookingClient: BookingClient,
    private val flightClient: FlightClient
) {

    @GetMapping
    fun checkinIndex(): String = "redirect:/web/checkin/passengers"

    @GetMapping("/passengers")
    fun lookupPassengers(
        @RequestParam(required = false) email: String?,
        @RequestParam(required = false) name: String?,
        model: Model
    ): String {
        if (email != null || name != null) {
            val passengers = userClient.searchPassengers(email = email, name = name)
            model.addAttribute("passengers", passengers)
        }

        model.addAttribute("searchEmail", email ?: "")
        model.addAttribute("searchName", name ?: "")
        return "checkin/passengers"
    }

    @GetMapping("/passengers/{id}")
    fun passengerDetails(@PathVariable id: UUID, model: Model): String {
        val passenger = userClient.getPassengerById(id)

        model.addAttribute("passenger", passenger)

        return "checkin/passenger-details"
    }

    // --- Booking lookup ---

    @GetMapping("/bookings")
    fun lookupBookings(
        @RequestParam(required = false) passengerId: UUID?,
        @RequestParam(required = false) passengerEmail: String?,
        @RequestParam(required = false) flightId: UUID?,
        @RequestParam(required = false) status: BookingStatus?,
        @RequestParam(required = false) travelDate: String?,
        model: Model
    ): String {
        if (passengerId != null || passengerEmail != null || flightId != null || status != null || travelDate != null) {
            val bookings = bookingClient.getBookings(
                flightId = flightId,
                passengerId = passengerId,
                passengerEmail = passengerEmail,
                status = status,
                travelDate = travelDate
            )

            model.addAttribute("bookings", bookings)
        }

        model.addAttribute("searchPassengerId", passengerId?.toString() ?: "")
        model.addAttribute("searchPassengerEmail", passengerEmail ?: "")
        model.addAttribute("searchFlightId", flightId?.toString() ?: "")
        model.addAttribute("searchStatus", status?.name ?: "")
        model.addAttribute("searchTravelDate", travelDate ?: "")
        model.addAttribute("statuses", BookingStatus.values())

        return "checkin/bookings"
    }

    @GetMapping("/bookings/{id}")
    fun bookingDetails(@PathVariable id: UUID, model: Model): String {
        val booking = bookingClient.getBookingById(id)
        val flight = flightClient.getFlightById(booking.flightId)

        val passengerNames = booking.tickets.associate { ticket ->
            ticket.passengerId to try {
                userClient.getPassengerById(ticket.passengerId).name
            } catch (e: Exception) {
                ticket.passengerId.toString()
            }
        }

        model.addAttribute("booking", booking)
        model.addAttribute("flight", flight)
        model.addAttribute("passengerNames", passengerNames)

        return "checkin/booking-details"
    }

    @PostMapping("/bookings/{bookingId}/assign-seat")
    fun assignSeat(
        @PathVariable bookingId: UUID,
        @RequestParam ticketId: UUID,
        @RequestParam seatNumber: String,
        redirectAttributes: RedirectAttributes
    ): String {
        return try {
            bookingClient
                .assignSeat(bookingId, ticketId, AssignSeatRequest(seatNumber))
            redirectAttributes
                .addFlashAttribute(
                    "successMessage", "Seat $seatNumber assigned successfully."
                )

            "redirect:/web/checkin/bookings/$bookingId"
        } catch (e: Exception) {
            val msg = e.message?.substringAfter("\"message\":\"")?.substringBefore("\"")
                ?: e.message
                ?: "Failed to assign seat."

            redirectAttributes
                .addFlashAttribute(
                    "errorMessage", msg
                )

            "redirect:/web/checkin/bookings/$bookingId"
        }
    }
}
