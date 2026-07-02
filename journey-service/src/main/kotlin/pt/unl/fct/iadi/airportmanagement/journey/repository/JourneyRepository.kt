package pt.unl.fct.iadi.airportmanagement.journey.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import java.util.UUID

@Repository
interface JourneyRepository: JpaRepository<Journey, UUID> {

    fun findByPassengerIdOrderByTravelDateDescCreatedAtDesc(passengerId: UUID): List<Journey>

    fun existsByBookingIdAndPassengerId(
        bookingId: UUID,
        passengerId: UUID
    ): Boolean

    fun findByPassengerId(passengerId: UUID): List<Journey>
    fun findJourneyById(id: UUID): Journey
    fun existsJourneyByBookingIdAndPassengerId(bookingId: UUID, passengerId: UUID): Boolean
    fun findJourneysByFlightId(flightId: UUID): MutableList<Journey>
    fun findJourneysByBookingId(bookingId: UUID): MutableList<Journey>
    fun findJourneyByBookingIdAndPassengerId(bookingId: UUID, passengerId: UUID): Journey
}