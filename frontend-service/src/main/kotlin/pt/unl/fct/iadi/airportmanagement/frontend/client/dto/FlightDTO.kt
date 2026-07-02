package pt.unl.fct.iadi.airportmanagement.frontend.client.dto

import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

data class FlightScheduleDTO(
    var plannedDeparture: LocalTime,
    var plannedArrival: LocalTime,
    val daysOfOperations: Set<DayOfWeek>
)

data class IntermediateStopDTO(
    val airportCode: String,
    var stopOrder: Int
)

data class FlightDTO(
    val id: UUID? = null,
    val flightNumber: String,
    val airlineIataCode: String,
    var aircraftTypeId: UUID,
    val departureAirportCode: String,
    val arrivalAirportCode: String,
    var status: String,
    var schedule: FlightScheduleDTO,
    val intermediateStops: List<IntermediateStopDTO> = emptyList(),
    val amenityIds: Set<UUID> = emptySet(),
    val amenities: Set<AmenityDTO> = emptySet()
)
