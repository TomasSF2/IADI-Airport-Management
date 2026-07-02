package pt.unl.fct.iadi.airportmanagement.baggage.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageItem
import java.util.UUID

@Repository
interface BaggageItemRepository : JpaRepository<BaggageItem, UUID> {
    fun existsByTagNumberIgnoreCase(tagNumber: String): Boolean
    fun findByClaimIdOrderByTagNumber(claimId: UUID): List<BaggageItem>
}
