package pt.unl.fct.iadi.airportmanagement.airline.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "airlines")
class Airline(
    @Id
    var iataCode: String,

    @Column(nullable = false)
    var name: String,

    @OneToMany(mappedBy = "airline", cascade = [CascadeType.ALL], orphanRemoval = true)
    var aircraftTypes: MutableList<AircraftType> = mutableListOf()
)
