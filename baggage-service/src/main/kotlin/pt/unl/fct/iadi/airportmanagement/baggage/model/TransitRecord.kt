package pt.unl.fct.iadi.airportmanagement.baggage.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "transit_records")
class TransitRecord(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baggage_item_id", nullable = false)
    var baggageItem: BaggageItem,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handling_zone_id", nullable = false)
    var handlingZone: HandlingZone,

    @Column(nullable = false)
    var transitTime: LocalDateTime = LocalDateTime.now()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
