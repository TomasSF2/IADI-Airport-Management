package pt.unl.fct.iadi.airportmanagement.baggage.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.baggage.model.TransitRecord
import java.util.UUID

@Repository
interface TransitRecordRepository : JpaRepository<TransitRecord, UUID> {
    fun findByBaggageItemIdOrderByTransitTimeDesc(baggageItemId: UUID): List<TransitRecord>
}
