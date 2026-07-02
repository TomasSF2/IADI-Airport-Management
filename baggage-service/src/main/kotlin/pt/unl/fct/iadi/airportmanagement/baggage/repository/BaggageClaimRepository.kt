package pt.unl.fct.iadi.airportmanagement.baggage.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageClaim
import java.util.UUID

@Repository
interface BaggageClaimRepository : JpaRepository<BaggageClaim, UUID> {
    fun existsByBookingIdAndPassengerId(bookingId: UUID, passengerId: UUID): Boolean

    fun findByPassengerIdOrderByCreatedAtDesc(passengerId: UUID): List<BaggageClaim>

    @Query(
        """
        SELECT claim
        FROM BaggageClaim claim
        WHERE (:passengerId IS NULL OR claim.passengerId = :passengerId)
          AND (:bookingId IS NULL OR claim.bookingId = :bookingId)
          AND (:flightId IS NULL OR claim.flightId = :flightId)
        ORDER BY claim.createdAt DESC
        """
    )
    fun searchClaims(
        @Param("passengerId") passengerId: UUID?,
        @Param("bookingId") bookingId: UUID?,
        @Param("flightId") flightId: UUID?
    ): List<BaggageClaim>
}
