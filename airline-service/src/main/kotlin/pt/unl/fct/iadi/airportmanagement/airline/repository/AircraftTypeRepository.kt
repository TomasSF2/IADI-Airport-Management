package pt.unl.fct.iadi.airportmanagement.airline.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import java.util.UUID

@Repository
interface AircraftTypeRepository : JpaRepository<AircraftType, UUID> {
    fun findByIdAndAirlineIataCode(id: UUID, iataCode: String): AircraftType?

    // TODO - this can be changed to list or not?
    fun findAllByAirlineIataCode(airlineIataCode: String): MutableList<AircraftType>
}
