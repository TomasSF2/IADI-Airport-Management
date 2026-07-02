package pt.unl.fct.iadi.airportmanagement.flight.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "flights")
class Flight(
    @Id
    var id: UUID? = null,

    @Column(nullable = false)
    var flightNumber: String,

    @Column(nullable = false)
    var airlineIataCode: String,

    @Column(nullable = false)
    var aircraftTypeId: UUID,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: FlightStatus,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "departure_airport_code",
        nullable = false)
    var departureAirport: Airport,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "arrival_airport_code",
        nullable = false)
    var arrivalAirport: Airport,

    @OneToOne(
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "schedule_id",
        nullable = false,
        unique = true
    )
    var schedule: FlightSchedule,

    @OneToMany(
        mappedBy = "flight",
        cascade = [CascadeType.ALL],
        orphanRemoval = true)
    var intermediateStops: MutableList<IntermediateStop> = mutableListOf(),

    @ManyToMany
    @JoinTable(
        name = "flight_amenity",
        joinColumns = [JoinColumn(name = "flight_id")],
        inverseJoinColumns = [JoinColumn(name = "amenity_id")]
    )
    var amenities: MutableList<Amenity> = mutableListOf()
) {
    @PrePersist
    fun generateId() {
        if(id == null) {
            id = UUID.randomUUID()
        }
    }
}
