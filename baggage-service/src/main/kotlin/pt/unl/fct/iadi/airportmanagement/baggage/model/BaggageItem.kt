package pt.unl.fct.iadi.airportmanagement.baggage.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.util.UUID

@Entity
@Table(name = "baggage_items")
class BaggageItem(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    var claim: BaggageClaim,

    @Column(nullable = false, unique = true)
    var tagNumber: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: ItemStatus = ItemStatus.REGISTERED,

    @OneToMany(mappedBy = "baggageItem", fetch = FetchType.LAZY)
    var transitRecords: MutableSet<TransitRecord> = mutableSetOf(),

    @OneToMany(mappedBy = "baggageItem", fetch = FetchType.LAZY)
    var lostAndFoundReports: MutableSet<LostAndFoundReport> = mutableSetOf()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
