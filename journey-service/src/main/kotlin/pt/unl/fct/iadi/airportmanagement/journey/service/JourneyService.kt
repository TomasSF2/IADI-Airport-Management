package pt.unl.fct.iadi.airportmanagement.journey.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.unl.fct.iadi.airportmanagement.journey.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.journey.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.CreateJourneyRequest
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.journey.controller.dto.toDTO
import pt.unl.fct.iadi.airportmanagement.journey.controller.exception.DuplicateJourneyException
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyHistory
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import pt.unl.fct.iadi.airportmanagement.journey.repository.JourneyRepository
import pt.unl.fct.iadi.airportmanagement.journey.security.CustomAuthenticationDetails
import java.time.LocalDateTime
import java.util.UUID

@Service
class JourneyService(
    private val journeyRepository: JourneyRepository,
    private val bookingClient: BookingClient,
    private val flightClient: FlightClient
) {
    @Transactional(readOnly = true)
    fun getMyJourneys(): List<JourneyDTO> {
        val passengerId = currentPassengerId()

        return journeyRepository
            .findByPassengerIdOrderByTravelDateDescCreatedAtDesc(passengerId)
            .map { journey -> journey.toDTOWithFlight() }
    }

    @Transactional(readOnly = true)
    fun getJourneyById(id: UUID): JourneyDTO {
        val journey = journeyRepository.findJourneyById(id)
        return journey.toDTOWithFlight()
    }

    @Transactional
    fun createJourney(journeyDTO: CreateJourneyRequest): JourneyDTO {
        if(journeyRepository.existsJourneyByBookingIdAndPassengerId(journeyDTO.bookingId, journeyDTO.passengerId)) {
            throw DuplicateJourneyException()
        }

        val now = LocalDateTime.now()

        val journey = Journey(
            bookingId = journeyDTO.bookingId,
            passengerId = journeyDTO.passengerId,
            flightId = journeyDTO.flightId,
            travelDate = journeyDTO.travelDate,
            status = JourneyStatus.BOOKED,
            createdAt = now
        )

        journey.history.add(
            JourneyHistory(
                journey = journey,
                stateReached = JourneyStatus.BOOKED,
                timestamp = now
            )
        )

        val savedJourney = journeyRepository.save(journey)

        return savedJourney.toDTO()
    }

    @Transactional
    fun updateJourneysByFlightStatus(
        flightId: UUID,
        journeyStatus: JourneyStatus
    ) {
        val journeys = journeyRepository.findJourneysByFlightId(flightId)

        journeys.forEach { journey ->
            updateJourneyStatus(journey, journeyStatus)
        }
    }

    @Transactional
    fun updateJourneyByBookingAndPassenger(
        bookingId: UUID,
        passengerId: UUID,
        status: JourneyStatus
    ): JourneyDTO {
        val journey = journeyRepository.findJourneyByBookingIdAndPassengerId(
            bookingId = bookingId,
            passengerId = passengerId
        )
        updateJourneyStatus(journey, status)

        return journey.toDTO()
    }

    @Transactional
    fun updateJourneysByBooking(
        bookingId: UUID,
        status: JourneyStatus
    ) {
        val journeys = journeyRepository.findJourneysByBookingId(bookingId)

        journeys.forEach { journey ->
            updateJourneyStatus(journey, status)
        }
    }

    private fun updateJourneyStatus(
        journey: Journey,
        newStatus: JourneyStatus
    ) {
        if (journey.status == JourneyStatus.COMPLETED || journey.status == JourneyStatus.CANCELLED) {
            return
        }

        if (journey.status == newStatus) {
            return
        }

        journey.status = newStatus

        journey.history.add(
            JourneyHistory(
                id = UUID.randomUUID(),
                journey = journey,
                stateReached = newStatus,
                timestamp = LocalDateTime.now()
            )
        )
    }

    private fun Journey.toDTOWithFlight(): JourneyDTO {
        val flight = flightClient.getFlightById(this.flightId)
        return this.toDTO(flight)
    }

    private fun currentPassengerId(): UUID {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalAccessException("Authentication required")

        val details = authentication.details as? CustomAuthenticationDetails
            ?: throw IllegalAccessException("Invalid authentication details")

        return details.passengerId
            ?: throw IllegalAccessException("Passenger account has no passenger profile")
    }
}