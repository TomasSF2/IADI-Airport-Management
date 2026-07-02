package pt.unl.fct.iadi.airportmanagement.frontend.controller

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.frontend.client.BaggageClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BaggageClaimDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BookingDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BookingStatus
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.ItemStatus
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.OpenBaggageClaimRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.RegisterBaggageItemRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.UpdateBaggageItemStatusRequest
import pt.unl.fct.iadi.airportmanagement.frontend.security.FrontendPrincipal
import java.util.UUID

@Controller
@RequestMapping("/web/baggage")
class BaggageController(
    private val baggageClient: BaggageClient,
    private val bookingClient: BookingClient,
    private val flightClient: FlightClient
) {

    @GetMapping("/my")
    fun myBaggage(model: Model): String {
        val claims = baggageClient.getClaims()
        val claimsByBookingId = claims.associateBy { it.bookingId }

        val checkedInBookings = bookingClient.getBookings(status = BookingStatus.CHECKED_IN)
        val checkedInBookingViews = checkedInBookings.map { booking ->
            BaggageBookingView(
                booking = booking,
                flight = flightClient.getFlightById(booking.flightId),
                claim = booking.id?.let { claimsByBookingId[it] }
            )
        }

        val claimViews = claims.map { claim ->
            BaggageClaimView(
                claim = claim,
                booking = bookingClient.getBookingById(claim.bookingId),
                flight = flightClient.getFlightById(claim.flightId)
            )
        }

        model.addAttribute("checkedInBookings", checkedInBookingViews)
        model.addAttribute("claims", claimViews)
        return "baggage/my"
    }

    @PostMapping("/claims")
    fun openClaim(
        @RequestParam bookingId: UUID,
        @RequestParam flightId: UUID
    ): String {
        baggageClient.openClaim(
            OpenBaggageClaimRequest(
                passengerId = currentPassengerId(),
                bookingId = bookingId,
                flightId = flightId
            )
        )

        return "redirect:/web/baggage/my"
    }

    @PostMapping("/claims/{claimId}/items")
    fun registerItem(
        @PathVariable claimId: UUID,
        @RequestParam tagNumber: String
    ): String {
        baggageClient.registerItem(
            claimId = claimId,
            request = RegisterBaggageItemRequest(tagNumber = tagNumber)
        )

        return "redirect:/web/baggage/my"
    }

    @GetMapping("/manage")
    fun baggageManagement(model: Model): String {
        val claimViews = baggageClient.getClaims().map { claim ->
            BaggageClaimView(
                claim = claim,
                booking = bookingClient.getBookingById(claim.bookingId),
                flight = flightClient.getFlightById(claim.flightId)
            )
        }

        model.addAttribute("claims", claimViews)
        return "baggage/manage"
    }

    @PostMapping("/items/{itemId}/status")
    fun updateItemStatus(
        @PathVariable itemId: UUID,
        @RequestParam status: ItemStatus
    ): String {
        baggageClient.updateItemStatus(
            itemId = itemId,
            request = UpdateBaggageItemStatusRequest(status = status)
        )

        return "redirect:/web/baggage/manage"
    }

    private fun currentPassengerId(): UUID {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalAccessException("Authentication required")

        val principal = authentication.principal as? FrontendPrincipal
            ?: throw IllegalAccessException("Invalid authenticated user")

        return principal.passengerId
            ?: throw IllegalAccessException("Passenger account has no passenger profile")
    }
}

data class BaggageBookingView(
    val booking: BookingDTO,
    val flight: FlightDTO,
    val claim: BaggageClaimDTO?
)

data class BaggageClaimView(
    val claim: BaggageClaimDTO,
    val booking: BookingDTO,
    val flight: FlightDTO
)