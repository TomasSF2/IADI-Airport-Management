package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.UserClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.CreateBookingRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.PassengerDTO
import java.time.LocalDate
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.TravelClass
import java.math.BigDecimal
import java.util.UUID

@Controller
@RequestMapping("/web/bookings")
class BookingController(
    private val bookingClient: BookingClient,
    private val userClient: UserClient,
    private val flightClient: FlightClient
) {

    @GetMapping("/my")
    fun myBookings(@RequestParam(required = false) travelDate: String?, model: Model): String {
        val bookings = bookingClient.getBookings(travelDate = travelDate)
        val bookingsWithFlights = bookings.map { booking ->
            val flight = flightClient.getFlightById(booking.flightId)
            Pair(booking, flight)
        }

        model.addAttribute("bookings", bookingsWithFlights)
        model.addAttribute("travelDate", travelDate ?: "")

        return "bookings/list"
    }

    @GetMapping("/{id}")
    fun bookingDetails(@PathVariable id: UUID, model: Model): String {
        val booking = bookingClient.getBookingById(id)
        val flight = flightClient.getFlightById(booking.flightId)

        val passengersMap = booking.tickets.associate { ticket ->
            ticket.passengerId to runCatching { userClient.getPassengerById(ticket.passengerId) }.getOrNull()
        }

        model.addAttribute("booking", booking)
        model.addAttribute("flight", flight)
        model.addAttribute("passengersMap", passengersMap)

        return "bookings/details"
    }

    @GetMapping("/create")
    fun createBookingForm(
        @RequestParam flightId: UUID,
        @RequestParam(required = false) travelDate: String?,
        model: Model
    ): String {
        if (travelDate.isNullOrBlank()) {
            model.addAttribute(
                "message",
                "No travel date provided. Please search for flights and select a date.")
            return "error"
        }

        val parsedDate = runCatching {
            LocalDate.parse(travelDate)
        }.getOrNull()
        if (parsedDate == null) {
            model.addAttribute(
                "message",
                "Invalid travel date format: \"$travelDate\".")
            return "error"
        }

        val flight = flightClient.getFlightById(flightId)
        val dayOfWeek = parsedDate.dayOfWeek

        if (dayOfWeek !in flight.schedule.daysOfOperations) {
            val operationalDays = flight.schedule.daysOfOperations
                .sortedBy { it.value }
                .joinToString(", ") {
                    it.name.lowercase()
                        .replaceFirstChar(Char::titlecaseChar)
                }
            model.addAttribute(
                "message",
                "Flight ${flight.flightNumber} does not operate on ${dayOfWeek.name.lowercase().replaceFirstChar(Char::titlecaseChar)}s. " +
                "This flight operates on: $operationalDays."
            )
            return "error"
        }

        model.addAttribute("flightId", flightId)
        model.addAttribute("flight", flight)
        model.addAttribute("travelDate", travelDate)
        return "bookings/create"
    }

    @PostMapping
    fun createBooking(
        @RequestParam flightId: UUID,
        @RequestParam travelDate: String,
        @RequestParam(required = false) passengerIds: Set<UUID>?,
        @RequestParam travelClass: TravelClass,
        @RequestParam pricePaid: BigDecimal
    ): String {
        val request = CreateBookingRequest(
            flightId = flightId,
            travelDate = LocalDate.parse(travelDate),
            passengerIds = passengerIds ?: emptySet(),
            travelClass = travelClass,
            pricePaid = pricePaid
        )

        bookingClient.createBooking(request)

        return "redirect:/web/bookings/my"
    }

    @DeleteMapping("/{id}")
    fun cancelBooking(@PathVariable id: UUID): String {
        bookingClient.cancelBooking(id)

        return "redirect:/web/bookings/my"
    }

    @GetMapping("/search-passenger")
    @ResponseBody
    fun searchPassenger(@RequestParam email: String): ResponseEntity<PassengerDTO> {
        return try {
            val passenger = userClient.searchPassengers(email = email).firstOrNull()
            if (passenger != null) ResponseEntity.ok(passenger)
            else ResponseEntity.notFound().build()
        } catch (e: Exception) {
            ResponseEntity.notFound().build()
        }
    }

    // --- HTMX endpoints ---

    @GetMapping("/htmx/add-passenger")
    fun htmxAddPassenger(@RequestParam query: String, model: Model): String {
        val passenger = runCatching {
            if (query.contains("@"))
                userClient.searchPassengers(email = query).firstOrNull()
            else
                userClient.searchPassengers(username = query).firstOrNull()
        }.getOrNull()

        model.addAttribute("passenger", passenger)
        model.addAttribute("passengerQuery", query)

        return "bookings/fragments/htmx-passengers :: passenger-added"
    }

    @GetMapping("/htmx/empty")
    @ResponseBody
    fun htmxEmpty(): String = ""
}
