package pt.unl.fct.iadi.airportmanagement.journey.client.dto

import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

enum class FlightStatus {
    SCHEDULED,
    DELAYED,
    BOARDING,
    DEPARTED,
    ARRIVED,
    CANCELLED
}

data class FlightDTO(
    val id: UUID?,
    val flightNumber: String,
    val airlineIataCode: String,
    val aircraftTypeId: UUID,
    val departureAirportCode: String,
    val arrivalAirportCode: String,
    val status: FlightStatus,
    val schedule: FlightScheduleDTO,
    val intermediateStops: List<IntermediateStopDTO> = emptyList(),
    val amenityIds: Set<UUID> = emptySet(),
    val amenities: List<AmenityDTO> = emptyList()
)

data class FlightScheduleDTO(
    val plannedDeparture: LocalTime,
    val plannedArrival: LocalTime,
    val daysOfOperations: Set<DayOfWeek>
)

data class IntermediateStopDTO(
    val airportCode: String,
    val stopOrder: Int
)

data class AmenityDTO(
    val id: UUID?,
    val name: String,
    val description: String
)
