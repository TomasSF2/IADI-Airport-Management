package pt.unl.fct.iadi.airportmanagement.journey.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyHistory
import java.util.UUID

@Repository
interface JourneyHistoryRepository : JpaRepository<JourneyHistory, UUID>{
    fun findByJourneyIdOrderByTimestampAsc(journeyId: UUID): List<JourneyHistory>
}