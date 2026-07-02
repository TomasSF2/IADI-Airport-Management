package pt.unl.fct.iadi.airportmanagement.booking.controller.dto

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import pt.unl.fct.iadi.airportmanagement.booking.model.TravelClass
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class CreateBookingRequest(
    @field:NotNull(message = "Flight ID is required")
    var flightId: UUID,

    @field:NotNull(message = "Travel date is required")
    var travelDate: LocalDate,

    val passengerIds: Set<UUID> = emptySet(),

    val travelClass: TravelClass = TravelClass.ECONOMY,

    @field:DecimalMin(value = "0.00", message = "Price paid cannot be negative")
    val pricePaid: BigDecimal = BigDecimal.ZERO
)
