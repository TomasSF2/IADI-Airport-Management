package pt.unl.fct.iadi.airportmanagement.flight.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import pt.unl.fct.iadi.airportmanagement.flight.client.AirlineClient
import pt.unl.fct.iadi.airportmanagement.flight.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.flight.client.dto.UpdateJourneysByFlightStatusRequest
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AirportDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.AmenityDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.FlightDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.IntermediateStopDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.dto.toDTO
import pt.unl.fct.iadi.airportmanagement.flight.controller.exception.DuplicateFlightNumberException
import pt.unl.fct.iadi.airportmanagement.flight.model.Airport
import pt.unl.fct.iadi.airportmanagement.flight.model.Amenity
import pt.unl.fct.iadi.airportmanagement.flight.model.Flight
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightSchedule
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import pt.unl.fct.iadi.airportmanagement.flight.model.IntermediateStop
import pt.unl.fct.iadi.airportmanagement.flight.repository.AirportRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.AmenityRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.FlightRepository
import pt.unl.fct.iadi.airportmanagement.flight.security.IsAirlineRepresentativeForCorrectAirline
import java.time.LocalDate
import java.util.UUID

@Service
class FlightService(
    private val flightRepository: FlightRepository,
    private val airportRepository: AirportRepository,
    private val airlineClient: AirlineClient,
    private val amenityRepository: AmenityRepository,
    private val journeyClient: JourneyClient

) {

    @Transactional
    fun createFlight(flightDTO: FlightDTO): FlightDTO {
        validateFlightRequest(flightDTO)

        val departureAirport = fetchAirport(flightDTO.departureAirportCode)
        val arrivalAirport = fetchAirport(flightDTO.arrivalAirportCode)
        val amenities = fetchAmenities(flightDTO.amenityIds)

        val flight = mapToEntity(flightDTO, departureAirport, arrivalAirport)
        flight.amenities.addAll(amenities)

        val stops = mapIntermediateStops(
            flight, flightDTO.intermediateStops, departureAirport, arrivalAirport
        )
        flight.intermediateStops.addAll(stops)

        return flightRepository.save(flight).toDTO()
    }

    fun getAllFlights(origin: String?, destination: String?, travelDate: LocalDate?): List<FlightDTO> {
        val dayOfWeek = travelDate?.dayOfWeek

        return flightRepository.searchByRouteAndDepartureDate(
            origin = origin,
            destination = destination,
            dayOfWeek = dayOfWeek
        ).map { it.toDTO() }
    }

    fun getFlightById(id: UUID): FlightDTO {
        return flightRepository.findById(id)
            .orElseThrow { NoSuchElementException("Flight not found") }
            .toDTO()
    }

    fun getAllAirports(): List<AirportDTO> {
        val airports =  airportRepository.findAll()
        return airports.map { it.toDTO() }
    }

    fun getAllAmenities(): List<AmenityDTO> {
        val amenities = amenityRepository.findAll()
        return amenities.map { it.toDTO() }
    }

    fun updateFlightStatus(id: UUID, status: FlightStatus): FlightDTO {
        val flight = flightRepository.findById(id)
            .orElseThrow { NoSuchElementException("Flight not found") }

        flight.status = status

        val savedFlight = flightRepository.save(flight)

        val journeyStatus = when (status) {
            FlightStatus.DEPARTED -> "IN_FLIGHT"
            FlightStatus.ARRIVED -> "ARRIVED"
            FlightStatus.CANCELLED -> "CANCELLED"

            FlightStatus.SCHEDULED,
            FlightStatus.DELAYED,
            FlightStatus.BOARDING -> null
        }

        if (journeyStatus != null) {
            journeyClient.updateJourneysByFlightStatus(
                flightId = savedFlight.id!!,
                request = UpdateJourneysByFlightStatusRequest(
                    journeyStatus
                )
            )
        }

        return savedFlight.toDTO()
    }

    /***
     * Helpers
     */

    private fun validateFlightRequest(dto: FlightDTO) {
        require(dto.departureAirportCode != dto.arrivalAirportCode) {
            "Departure and arrival airports cannot be the same"
        }
        require(dto.schedule.daysOfOperations.isNotEmpty() ) {
            throw IllegalArgumentException("At least one day of operation is required")
        }
        // airline must exist and have the aircraft type
        if (!airlineClient.verifyAircraftType(dto.airlineIataCode, dto.aircraftTypeId)) {
            throw IllegalArgumentException("Invalid airline or aircraft type")
        }

        if (flightRepository.existsByAirlineIataCodeAndFlightNumber(dto.airlineIataCode, dto.flightNumber)) {
            throw DuplicateFlightNumberException(
                "Flight number ${dto.flightNumber} already exists for airline ${dto.airlineIataCode}"
            )
        }
    }

    private fun fetchAirport(code: String): Airport {
        return airportRepository.findById(code)
            .orElseThrow { NoSuchElementException("Airport not found: $code") }
    }

    private fun fetchAmenities(ids: Set<UUID>): List<Amenity> {
        if (ids.isEmpty()) return emptyList()

        // TODO - this makes more sense to be enventually a query instead of doing in here
        val amenities = amenityRepository.findAllById(ids).toList()
        if (amenities.size != ids.size) {
            throw IllegalArgumentException("One or more amenities were not found")
        }
        return amenities
    }

    private fun mapToEntity(dto: FlightDTO, dep: Airport, arr: Airport): Flight {
        return Flight(
            flightNumber = dto.flightNumber,
            airlineIataCode = dto.airlineIataCode,
            aircraftTypeId = dto.aircraftTypeId,
            status = dto.status,
            departureAirport = dep,
            arrivalAirport = arr,
            schedule = FlightSchedule(
                plannedDeparture = dto.schedule.plannedDeparture,
                plannedArrival = dto.schedule.plannedArrival,
                daysOfOperations = dto.schedule.daysOfOperations.toMutableSet()
            )
        )
    }

    private fun mapIntermediateStops(
        flight: Flight,
        stops: List<IntermediateStopDTO>,
        dep: Airport,
        arr: Airport
    ): List<IntermediateStop> {
        val orders = stops.map { it.stopOrder }
        require(orders.all { it > 0 }) { "Stop order must be > 0" }
        require(orders.distinct().size == orders.size) { "Stop orders must be unique" }

        return stops.sortedBy { it.stopOrder }.map { stopDTO ->
            if (stopDTO.airportCode == dep.code || stopDTO.airportCode == arr.code) {
                throw IllegalArgumentException("Stop cannot be origin or destination")
            }
            IntermediateStop(
                flight = flight,
                stopOrder = stopDTO.stopOrder,
                airport = fetchAirport(stopDTO.airportCode)
            )
        }
    }
}
