package pt.unl.fct.iadi.airportmanagement.user.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import java.util.Optional
import java.util.UUID

@Repository
interface PassengerRepository : JpaRepository<Passenger, UUID> {
    fun findByEmailIgnoreCase(email: String): Optional<Passenger>
    fun findByNameContainingIgnoreCase(name: String): List<Passenger>
    fun findByUserUsername(username: String): Optional<Passenger>

    @Query(
        """
        SELECT p
        FROM Passenger p
        WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')))
          AND (:email IS NULL OR LOWER(p.email) = LOWER(:email))
        """
    )
    fun searchPassengers(
        @Param("name") name: String?,
        @Param("email") email: String?
    ): List<Passenger>
}