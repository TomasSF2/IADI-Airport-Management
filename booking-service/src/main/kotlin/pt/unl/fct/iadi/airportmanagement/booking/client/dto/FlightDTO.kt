package pt.unl.fct.iadi.airportmanagement.booking.client.dto

import java.util.UUID

data class FlightDTO (
    val id: UUID,
    val status: FlightStatus
)

enum class FlightStatus {
    SCHEDULED,
    DELAYED,
    CANCELLED,
    DEPARTED,
    ARRIVED
}
