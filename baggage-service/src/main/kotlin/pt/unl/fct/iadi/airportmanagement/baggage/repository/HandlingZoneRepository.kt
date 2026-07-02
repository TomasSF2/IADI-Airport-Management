package pt.unl.fct.iadi.airportmanagement.baggage.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.baggage.model.HandlingZone
import java.util.UUID

@Repository
interface HandlingZoneRepository : JpaRepository<HandlingZone, UUID> {
    fun findByTerminalIgnoreCaseOrderByZoneType(terminal: String): List<HandlingZone>
}
