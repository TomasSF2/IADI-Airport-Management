package pt.unl.fct.iadi.airportmanagement.journey.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "journeys")
class Journey(
    @Id
    var id: UUID? = null,

    @Column(name = "booking_id", nullable = false)
    var bookingId: UUID,

    @Column(name = "passenger_id", nullable = false)
    var passengerId: UUID,

    @Column(name = "flight_id", nullable = false)
    var flightId: UUID,

    @Column(name = "travel_date", nullable = false)
    var travelDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: JourneyStatus = JourneyStatus.BOOKED,

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @OneToMany(
        mappedBy = "journey",
        cascade = [CascadeType.ALL],
        orphanRemoval = true
    )
    @OrderBy("timestamp ASC")
    var history: MutableList<JourneyHistory> = mutableListOf()
) {
    @PrePersist
    fun onCreate() {
        if (id == null) {
            id = UUID.randomUUID()
        }
        val now = LocalDateTime.now()
        createdAt = now
    }

    fun changeStatus(newStatus: JourneyStatus) {
        if (status != newStatus) {
            status = newStatus
            addHistory(newStatus)
        }
    }

    fun addHistory(state: JourneyStatus) {
        history.add(
            JourneyHistory(
                journey = this,
                stateReached = state
            )
        )
    }
}
