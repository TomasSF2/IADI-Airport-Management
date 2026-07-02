package pt.unl.fct.iadi.airportmanagement.user.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "passengers")
class Passenger(
    @Id
    var id: UUID? = null,

    var name: String,
    var email: String,

    @OneToOne
    @JoinColumn(name = "username")
    var user: AppUser? = null,

    @OneToMany(mappedBy = "passenger", cascade = [CascadeType.ALL], orphanRemoval = true)
    var documents: MutableList<TravelDocument> = mutableListOf()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}