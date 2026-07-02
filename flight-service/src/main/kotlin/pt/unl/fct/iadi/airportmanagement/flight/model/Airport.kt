package pt.unl.fct.iadi.airportmanagement.flight.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "airports")
class Airport (
    @Id
    var code: String,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var city: String,

    @Column(nullable = false)
    var country: String,
)
