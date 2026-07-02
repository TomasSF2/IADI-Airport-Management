package pt.unl.fct.iadi.airportmanagement.frontend.controller

import feign.FeignException
import jakarta.validation.Valid
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.*
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.FlightScheduleDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.IntermediateStopDTO
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.CreateFlightRequest
import pt.unl.fct.iadi.airportmanagement.frontend.controller.dto.SearchFlightRequest
import pt.unl.fct.iadi.airportmanagement.frontend.security.FrontendPrincipal
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

@Controller
@RequestMapping("/web/flights")
class FlightController(
    private val flightClient: FlightClient,
    private val airlineClient: AirlineClient,
) {

    private val logger = LoggerFactory.getLogger(FlightController::class.java)

    @GetMapping("/search")
    fun searchForm(model: Model): String {
        addAirportsToModel(model)

        if(!model.containsAttribute("search")) {
            model.addAttribute("search", SearchFlightRequest())
        }

        return "flights/search"
    }

    @GetMapping
    fun listFlights(
        @Valid @ModelAttribute("search") search: SearchFlightRequest,
        bindingResult: BindingResult,
        model: Model
    ): String {
        if (
            !search.origin.isNullOrBlank() &&
            !search.destination.isNullOrBlank() &&
            search.origin == search.destination
        ) {
            bindingResult.rejectValue(
                "destination",
                "CONFLICT",
                "Destination airport must be different from origin airport"
            )
        }
        if (bindingResult.hasErrors()) {
            addAirportsToModel(model)
            return "flights/search"
        }

        val flights = flightClient.getAllFlights(
            origin = search.origin,
            destination = search.destination,
            travelDate = search.date
        ).filter { it.status == "SCHEDULED" }

        model.addAttribute("flights", flights)
        model.addAttribute("origin", search.origin)
        model.addAttribute("destination", search.destination)
        model.addAttribute("date", search.date)

        return "flights/list"
    }

    @GetMapping("/create")
    fun createForm(model: Model): String {
        val airlineIataCode = currentAirlineIataCode()

        val flight = CreateFlightRequest(
            airlineIataCode = airlineIataCode
        )

        model.addAttribute("airlineIataCode", airlineIataCode)

        if (!model.containsAttribute("flight")) {
            model.addAttribute("flight", flight)
        }

        addFlightFormModel(model, flight)

        return "flights/create"
    }

    @PostMapping
    fun createFlight(
        @Valid @ModelAttribute("flight") flight: CreateFlightRequest,
        bindingResult: BindingResult,
        model: Model
    ): String {
        if (bindingResult.hasErrors()) {
            addFlightFormModel(model, flight)
            return "flights/create"
        }

        if (flight.departureAirportCode == flight.arrivalAirportCode) {
            bindingResult.rejectValue(
                "arrivalAirportCode",
                "CONFLICT",
                "Arrival airport must be different from departure airport"
            )
            addFlightFormModel(model, flight)
            return "flights/create"
        }

        val filteredIntermediateStops = flight.intermediateStops
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }

        if(flight.intermediateStops.isNotEmpty()) {
            val airports = listOf(
                flight.departureAirportCode,
                flight.arrivalAirportCode,
            ) + filteredIntermediateStops

            if(airports.size != airports.toSet().size) {
                bindingResult.rejectValue(
                    "intermediateStops",
                    "CONFLICT",
                    "Departure airport, arrival airport and intermediate stops must all be different"
                )

                addFlightFormModel(model, flight)
                return "flights/create"
            }
        }

        if (flight.daysOfOperations.isEmpty()) {
            bindingResult.rejectValue("daysOfOperations", "required", "Must select at least one day of operation")
            addFlightFormModel(model, flight)
            return "flights/create"
        }
        if (flight.aircraftTypeId.isBlank()) {
            bindingResult.rejectValue("aircraftTypeId", "required", "Please select an aircraft type")
            addFlightFormModel(model, flight)
            return "flights/create"
        }

        return try {
            val intermediateStops = flight.intermediateStops
                .map { it.trim().uppercase() }
                .filter { it.isNotBlank() }
                .mapIndexed { index, airportCode ->
                    IntermediateStopDTO(
                        airportCode = airportCode,
                        stopOrder = index + 1
                    )
                }

            val amenityIds = flight.amenityIds
                .map { UUID.fromString(it) }
                .toSet()

            val flightDto = FlightDTO(
                flightNumber = flight.flightNumber,
                airlineIataCode = flight.airlineIataCode,
                aircraftTypeId = UUID.fromString(flight.aircraftTypeId),
                departureAirportCode = flight.departureAirportCode,
                arrivalAirportCode = flight.arrivalAirportCode,
                status = "SCHEDULED",
                schedule = FlightScheduleDTO(
                    plannedDeparture = LocalTime.parse(flight.plannedDepartureTime),
                    plannedArrival = LocalTime.parse(flight.plannedArrivalTime),
                    daysOfOperations = flight.daysOfOperations.map { DayOfWeek.valueOf(it) }.toSet()
                ),
                intermediateStops = intermediateStops,
                amenityIds = amenityIds,
            )
            flightClient.createFlight(flightDto)
            model.addAttribute("flightNumber", flight.flightNumber)
            "flights/success"
        } catch (ex: FeignException.Conflict) {
            bindingResult.rejectValue("flightNumber", "CONFLICT", "A flight with this flight number already exists")
            addFlightFormModel(model, flight)
            "flights/create"
        } catch (ex: FeignException.UnprocessableEntity) {
            bindingResult.reject("VALIDATION", ex.contentUTF8().ifBlank { "Invalid flight data" })
            addFlightFormModel(model, flight)
            "flights/create"
        } catch (ex: FeignException) {
            logger.error("Flight creation failed: HTTP ${ex.status()} — ${ex.contentUTF8()}")
            bindingResult.reject("ERROR", "Flight creation failed: ${ex.contentUTF8().ifBlank { "unexpected error (${ex.status()})" }}")
            addFlightFormModel(model, flight)
            "flights/create"
        }
    }

    private fun addFlightFormModel(
        model: Model,
        flight: CreateFlightRequest
    ) {
        model.addAttribute("daysOfWeek", DayOfWeek.entries)

        val airlineIataCode = flight.airlineIataCode
            .takeIf { it.isNotBlank() }
            ?: currentAirlineIataCode()

        val aircraftTypes = airlineClient.getAllAircraftTypes(airlineIataCode)
            .associate { aircraft ->
                aircraft.id.toString() to aircraft.modelName
            }

        model.addAttribute("aircraftTypes", aircraftTypes)

        addAirportsToModel(model)

        val amenities = flightClient.getAllAmenities()
            .sortedBy { it.name }
            .associate { amenity ->
                amenity.id.toString() to amenity.name
            }

        model.addAttribute( "amenities", amenities)

        val selectedDays = flight.daysOfOperations.toSet() ?: emptySet()

        val selectedDayMap = DayOfWeek.entries.associate { day ->
            day.name to selectedDays.contains(day.name)
        }

        model.addAttribute("selectedDayMap", selectedDayMap)

        val selectedAmenities = flight.amenityIds.toSet()

        val selectedAmenityMap = amenities.keys.associateWith { amenityId ->
            selectedAmenities.contains(amenityId)
        }

        model.addAttribute("selectedAmenityMap", selectedAmenityMap)

        val selectedStops = flight.intermediateStops
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }

        model.addAttribute("selectedStop1", selectedStops.getOrNull(0) ?: "")
        model.addAttribute("selectedStop2", selectedStops.getOrNull(1) ?: "")
        model.addAttribute("selectedStop3", selectedStops.getOrNull(2) ?: "")
    }

    private fun addAirportsToModel(model: Model) {
        val airports = flightClient.getAllAirports()
            .sortedBy { it.code }
            .associate { airport ->
                airport.code to "${airport.code} - ${airport.name}"
            }

        model.addAttribute("airports", airports)
    }

    private fun currentAirlineIataCode(): String {
        val auth = SecurityContextHolder.getContext().authentication
        val principal = auth.principal as? FrontendPrincipal

        return principal?.airlineIataCode ?: ""
    }
}

