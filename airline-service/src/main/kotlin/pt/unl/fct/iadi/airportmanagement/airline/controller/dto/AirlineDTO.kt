package pt.unl.fct.iadi.airportmanagement.airline.controller.dto

import pt.unl.fct.iadi.airportmanagement.airline.model.Airline

data class AirlineDTO(
    val iataCode: String,
    val name: String,
    val aircraftTypes: List<AircraftTypeSummaryDTO> = emptyList()
)

data class AircraftTypeSummaryDTO(
    val id: String?,
    val modelName: String
)

fun Airline.toDTO() = AirlineDTO(
    iataCode = iataCode,
    name = name,
    aircraftTypes = aircraftTypes.map {
        AircraftTypeSummaryDTO(
            id = it.id?.toString(),
            modelName = it.modelName
        )
    }
)