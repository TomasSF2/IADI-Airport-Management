package pt.unl.fct.iadi.airportmanagement.flight.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "intermediate_stops")
class IntermediateStop(
    @Id
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "flight_id",
        nullable = false)
    var flight: Flight,

    @Column(nullable = false)
    var stopOrder: Int,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "airport_code",
        nullable = false)
    var airport: Airport,
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
