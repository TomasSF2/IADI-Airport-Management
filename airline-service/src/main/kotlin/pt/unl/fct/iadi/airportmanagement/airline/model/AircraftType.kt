package pt.unl.fct.iadi.airportmanagement.airline.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "aircraft_types")
class AircraftType(
    @Id
    var id: UUID? = null,

    @Column(nullable = false)
    var modelName: String,

    @ManyToOne
    @JoinColumn(name = "airline_iata_code", nullable = false)
    var airline: Airline? = null
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}
