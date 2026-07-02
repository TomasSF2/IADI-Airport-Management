package pt.unl.fct.iadi.airportmanagement.booking.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "bookings")
class Booking(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(nullable = false)
    var flightId: UUID,

    @Column(nullable = false)
    var createdByUsername: String,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(nullable = false)
    var createdByPassengerId: UUID,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: BookingStatus = BookingStatus.CONFIRMED,

    @Column(nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var travelDate: java.time.LocalDate,

    @OneToMany(
        mappedBy = "booking",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.EAGER
    )
    var tickets: MutableSet<BookingTicket> = mutableSetOf()
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}