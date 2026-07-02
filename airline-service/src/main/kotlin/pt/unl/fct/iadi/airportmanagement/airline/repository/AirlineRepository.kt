package pt.unl.fct.iadi.airportmanagement.airline.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.airline.model.Airline
import java.util.UUID

@Repository
interface AirlineRepository : JpaRepository<Airline, String>
