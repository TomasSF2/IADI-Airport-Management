package pt.unl.fct.iadi.airportmanagement.baggage.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(
    name = "baggage_claims",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_baggage_claim_booking_passenger",
            columnNames = ["booking_id", "passenger_id"]
        )
    ]
)
class BaggageClaim(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "passenger_id", nullable = false)
    var passengerId: UUID,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "booking_id", nullable = false)
    var bookingId: UUID,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "flight_id", nullable = false)
    var flightId: UUID,

    @Column(nullable = false)
    var receiptIssued: Boolean = false,

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @OneToMany(
        mappedBy = "claim",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    var items: MutableSet<BaggageItem> = mutableSetOf()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
