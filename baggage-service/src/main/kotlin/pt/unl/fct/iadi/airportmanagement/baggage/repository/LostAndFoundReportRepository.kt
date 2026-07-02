package pt.unl.fct.iadi.airportmanagement.baggage.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.baggage.model.LostAndFoundReport
import pt.unl.fct.iadi.airportmanagement.baggage.model.LostItemStatus
import java.util.UUID

@Repository
interface LostAndFoundReportRepository : JpaRepository<LostAndFoundReport, UUID> {
    fun findByReportedByPassengerIdOrderByReportedAtDesc(passengerId: UUID): List<LostAndFoundReport>
    fun findByStatusOrderByReportedAtDesc(status: LostItemStatus): List<LostAndFoundReport>
}
