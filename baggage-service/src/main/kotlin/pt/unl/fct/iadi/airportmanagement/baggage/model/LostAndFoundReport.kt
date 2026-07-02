package pt.unl.fct.iadi.airportmanagement.baggage.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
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
@Table(name = "lost_and_found_reports")
class LostAndFoundReport(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(nullable = false)
    var reportedByPassengerId: UUID,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "baggage_item_id", nullable = true)
    var baggageItem: BaggageItem? = null,

    @Column(nullable = false, length = 1000)
    var description: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: LostItemStatus = LostItemStatus.OPEN,

    @Column(nullable = false)
    var reportedAt: LocalDateTime = LocalDateTime.now(),

    var resolvedAt: LocalDateTime? = null
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
