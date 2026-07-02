package pt.unl.fct.iadi.airportmanagement.user.model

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
@Table(name = "travel_documents")
class TravelDocument(
    @Id
    var id: UUID? = null,

    var documentNumber: String,
    var type: String, // PASSPORT, ID_CARD, etc. TODO maybe this can eventually be an enum
    var issuingCountry: String,

    @ManyToOne
    @JoinColumn(name = "passenger_id")
    var passenger: Passenger? = null
) {
    @PrePersist
    fun generateId() {
        if(id == null) {
            id = UUID.randomUUID()
        }
    }
}
