package pt.unl.fct.iadi.airportmanagement.frontend.controller.dto

data class CreateFlightRequest(
    var flightNumber: String = "",
    var airlineIataCode: String = "",
    var aircraftTypeId: String = "",
    var departureAirportCode: String = "",
    var arrivalAirportCode: String = "",
    var plannedDepartureTime: String = "",
    var plannedArrivalTime: String = "",
    var daysOfOperations: List<String> = emptyList(),
    var intermediateStops: List<String> = emptyList(),
    var amenityIds: List<String> = emptyList()
)

