package pt.unl.fct.iadi.airportmanagement.booking.model

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.util.UUID

@Entity
@Table(
    name = "booking_tickets",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_booking_ticket_passenger",
            columnNames = ["booking_id", "passenger_id"]
        )
    ]
)
class BookingTicket(
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @JdbcTypeCode(SqlTypes.BINARY)
    var booking: Booking,

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "passenger_id", nullable = false)
    var passengerId: UUID,

    @Column(name = "seat_number")
    var seatNumber: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var travelClass: TravelClass = TravelClass.ECONOMY,

    @Column(nullable = false, precision = 10, scale = 2)
    var pricePaid: BigDecimal = BigDecimal.ZERO
) {
    @PrePersist
    fun generateId() {
        if (id == null) {
            id = UUID.randomUUID()
        }
    }
}