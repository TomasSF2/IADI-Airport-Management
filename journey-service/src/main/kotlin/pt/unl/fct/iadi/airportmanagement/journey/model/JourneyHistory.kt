package pt.unl.fct.iadi.airportmanagement.journey.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "journey_history")
class JourneyHistory(
    @Id
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "journey_id", nullable = false)
    var journey: Journey,

    @Enumerated(EnumType.STRING)
    @Column(name = "state_reached", nullable = false)
    var stateReached: JourneyStatus,

    @Column(name = "timestamp", nullable = false)
    var timestamp: LocalDateTime = LocalDateTime.now()
) {
    @PrePersist
    fun onCreate() {
        if (id == null) {
            id = UUID.randomUUID()
        }

        timestamp = LocalDateTime.now()
    }
}