package pt.unl.fct.iadi.airportmanagement.baggage.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.util.UUID

@Entity
@Table(name = "handling_zones")
class HandlingZone(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @Column(nullable = false)
    var terminal: String,

    @Column(nullable = false)
    var zoneType: String,

    @OneToMany(mappedBy = "handlingZone", fetch = FetchType.LAZY)
    var transitRecords: MutableSet<TransitRecord> = mutableSetOf()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
