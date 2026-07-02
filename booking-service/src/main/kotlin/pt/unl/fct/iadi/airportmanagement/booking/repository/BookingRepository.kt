package pt.unl.fct.iadi.airportmanagement.booking.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import java.util.UUID

@Repository
interface BookingRepository : JpaRepository<Booking, UUID> {

    @Query(
        """
        SELECT DISTINCT b
        FROM Booking b
        LEFT JOIN b.tickets t
        WHERE (:flightId IS NULL OR b.flightId = :flightId)
          AND (:passengerId IS NULL OR t.passengerId = :passengerId)
          AND (:status IS NULL OR b.status = :status)
          AND (:travelDate IS NULL OR b.travelDate = :travelDate)
        ORDER BY b.createdAt DESC
        """
    )
    fun searchBookings(
        @Param("flightId") flightId: UUID?,
        @Param("passengerId") passengerId: UUID?,
        @Param("status") status: BookingStatus?,
        @Param("travelDate") travelDate: java.time.LocalDate?
    ): List<Booking>

    @Query(
        """
        SELECT DISTINCT b
        FROM Booking b
        JOIN b.tickets t
        WHERE t.passengerId = :passengerId
        ORDER BY b.createdAt DESC
        """
    )
    fun findAssociatedWithPassenger(
        @Param("passengerId") passengerId: UUID
    ): List<Booking>

    @Query(
        """
        SELECT COUNT(t)
        FROM BookingTicket t
        WHERE t.booking.flightId = :flightId
          AND t.seatNumber = :seatNumber
        """
    )
    fun countSeatTakenOnFlight(
        @Param("flightId") flightId: UUID,
        @Param("seatNumber") seatNumber: String
    ): Long

    @Query(
        """
        SELECT COUNT(t)
        FROM BookingTicket t
        WHERE t.booking.flightId = :flightId
          AND t.seatNumber = :seatNumber
          AND t.id <> :ticketId
        """
    )
    fun countSeatTakenOnFlightExcludingTicket(
        @Param("flightId") flightId: UUID,
        @Param("seatNumber") seatNumber: String,
        @Param("ticketId") ticketId: UUID
    ): Long
}