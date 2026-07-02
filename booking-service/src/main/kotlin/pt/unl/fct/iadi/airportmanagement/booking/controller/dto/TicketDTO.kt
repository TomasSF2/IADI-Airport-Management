package pt.unl.fct.iadi.airportmanagement.booking.controller.dto

import pt.unl.fct.iadi.airportmanagement.booking.model.BookingTicket
import pt.unl.fct.iadi.airportmanagement.booking.model.TravelClass
import java.math.BigDecimal
import java.util.UUID

data class TicketDTO(
    val id: UUID?,
    val passengerId: UUID,
    val seatNumber: String?,
    val travelClass: TravelClass,
    val pricePaid: BigDecimal
)
fun BookingTicket.toDTO() = TicketDTO(
    id = id,
    passengerId = passengerId,
    seatNumber = seatNumber,
    travelClass = travelClass,
    pricePaid = pricePaid
)