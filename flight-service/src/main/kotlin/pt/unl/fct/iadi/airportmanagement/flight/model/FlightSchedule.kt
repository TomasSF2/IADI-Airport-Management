package pt.unl.fct.iadi.airportmanagement.flight.model

import jakarta.persistence.*
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

@Entity
@Table(name = "flights_schedule")
class FlightSchedule (
    @Id
    var id: UUID? = null,

    @Column(nullable = false)
    var plannedDeparture: LocalTime,

    @Column(nullable = false)
    var plannedArrival: LocalTime,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "flight_schedule_days",
        joinColumns = [JoinColumn(name = "schedule_id")]
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    var daysOfOperations: MutableSet<DayOfWeek> = mutableSetOf()
) {
    @PrePersist
    fun generateId() {
        if(id == null) {
            id = UUID.randomUUID()
        }
    }
}
