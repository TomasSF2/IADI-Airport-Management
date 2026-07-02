package pt.unl.fct.iadi.airportmanagement.flight.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.flight.model.Flight
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import java.time.DayOfWeek
import java.util.UUID

@Repository
interface FlightRepository : JpaRepository<Flight, UUID> {

    @Query(
        """
        SELECT flight
        FROM Flight flight
        JOIN FETCH flight.schedule schedule
        JOIN FETCH flight.departureAirport
        JOIN FETCH flight.arrivalAirport
        LEFT JOIN schedule.daysOfOperations day
        WHERE (:origin IS NULL OR UPPER(flight.departureAirport.code) = UPPER(:origin))
          AND (:destination IS NULL OR UPPER(flight.arrivalAirport.code) = UPPER(:destination))
          AND (:dayOfWeek IS NULL OR day = :dayOfWeek)
        ORDER BY schedule.plannedDeparture ASC
        """
    )
    fun searchByRouteAndDepartureDate(
        @Param("origin") origin: String?,
        @Param("destination") destination: String?,
        @Param("dayOfWeek") dayOfWeek: DayOfWeek?,
    ): List<Flight>

    fun existsByAirlineIataCodeAndFlightNumber(airlineCode: String, flightNumber: String): Boolean
}
