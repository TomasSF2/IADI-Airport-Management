package pt.unl.fct.iadi.airportmanagement.flight.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "amenities")
class Amenity(
    @Id
    var id: UUID? = null,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var description: String,
) {
    @PrePersist
    fun generateId() {
        if(id == null) {
            id = UUID.randomUUID()
        }
    }
}
