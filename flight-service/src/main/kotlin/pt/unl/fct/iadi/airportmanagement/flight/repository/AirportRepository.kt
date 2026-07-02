package pt.unl.fct.iadi.airportmanagement.flight.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.flight.model.Airport

@Repository
interface AirportRepository : JpaRepository<Airport, String>
