package pt.unl.fct.iadi.airportmanagement.flight.controller.dto

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import pt.unl.fct.iadi.airportmanagement.flight.model.Flight
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import java.util.UUID

data class FlightDTO(
    val id: UUID? = null,

    @field:NotBlank(message = "Flight number is required")
    val flightNumber: String,

    @field:NotBlank(message = "Airline IATA code is required")
    val airlineIataCode: String,

    @field:NotNull(message = "Aircraft type ID is required")
    var aircraftTypeId: UUID,

    @field:NotBlank(message = "Departure airport code is required")
    val departureAirportCode: String,

    @field:NotBlank(message = "Arrival airport code is required")
    val arrivalAirportCode: String,

    @field:NotNull(message = "Flight status is required")
    var status: FlightStatus,

    @field:Valid
    @field:NotNull(message = "Schedule is required")
    var schedule: FlightScheduleDTO,

    val intermediateStops: List<IntermediateStopDTO> = emptyList(),

    val amenityIds: Set<UUID> = emptySet(),

    val amenities: List<AmenityDTO> = emptyList()
)
fun Flight.toDTO() = FlightDTO(
    id = id,
    flightNumber = flightNumber,
    airlineIataCode = airlineIataCode,
    aircraftTypeId = aircraftTypeId,
    departureAirportCode = departureAirport.code,
    arrivalAirportCode = arrivalAirport.code,
    status = status,
    schedule = FlightScheduleDTO(
        plannedDeparture = schedule.plannedDeparture,
        plannedArrival = schedule.plannedArrival,
        daysOfOperations = schedule.daysOfOperations.toSet()
    ),
    intermediateStops = intermediateStops
        .sortedBy { it.stopOrder }
        .map {
            IntermediateStopDTO(
                airportCode = it.airport.code,
                stopOrder = it.stopOrder
            )
        },
    amenityIds = amenities.mapNotNull { it.id }.toSet(),
    amenities = amenities.map {
        AmenityDTO(
            id = it.id,
            name = it.name,
            description = it.description
        )
    }
)