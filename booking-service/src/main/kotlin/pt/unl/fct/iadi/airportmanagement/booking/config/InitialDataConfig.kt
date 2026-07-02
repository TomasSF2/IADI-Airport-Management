package pt.unl.fct.iadi.airportmanagement.booking.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingTicket
import pt.unl.fct.iadi.airportmanagement.booking.model.TravelClass
import pt.unl.fct.iadi.airportmanagement.booking.repository.BookingRepository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Configuration
class InitialDataConfig {

    @Bean
    fun initBookings(
        bookingRepository: BookingRepository
    ) = CommandLineRunner {

        if (bookingRepository.count() == 0L) {
            val today = LocalDate.now()

            val flightTp101 = UUID.fromString("30000000-0000-0000-0000-000000000101")
            val flightTp102 = UUID.fromString("30000000-0000-0000-0000-000000000102")
            val flightAf202 = UUID.fromString("30000000-0000-0000-0000-000000000202")
            val flightTp901 = UUID.fromString("30000000-0000-0000-0000-000000000901")
            val flightTp902 = UUID.fromString("30000000-0000-0000-0000-000000000902")
            val flightTp903 = UUID.fromString("30000000-0000-0000-0000-000000000903")
            val flightAf901 = UUID.fromString("30000000-0000-0000-0000-000000000904")
            val flightTp904 = UUID.fromString("30000000-0000-0000-0000-000000000905")
            val flightLh901 = UUID.fromString("30000000-0000-0000-0000-000000000906")
            val flightTp999 = UUID.fromString("30000000-0000-0000-0000-000000000999")

            val passenger1Id = UUID.fromString("10000000-0000-0000-0000-000000000001")
            val passenger2Id = UUID.fromString("10000000-0000-0000-0000-000000000002")
            val passenger3Id = UUID.fromString("10000000-0000-0000-0000-000000000003")

            val bookings = listOf(
                createBooking(
                    id = bookingId(1),
                    flightId = flightTp101,
                    travelDate = today,
                    createdByUsername = "passenger1",
                    createdByPassengerId = passenger1Id,
                    status = BookingStatus.CONFIRMED,
                    createdAt = LocalDateTime.now().minusDays(1),
                    tickets = listOf(
                        ticket(1, passenger1Id, "12A", TravelClass.ECONOMY, "120.00"),
                        ticket(2, passenger2Id, "12B", TravelClass.ECONOMY, "120.00")
                    )
                ),

                createBooking(
                    id = bookingId(2),
                    flightId = flightTp102,
                    travelDate = today.plusDays(1),
                    createdByUsername = "passenger1",
                    createdByPassengerId = passenger1Id,
                    status = BookingStatus.CONFIRMED,
                    createdAt = LocalDateTime.now().minusHours(18),
                    tickets = listOf(
                        ticket(3, passenger1Id, null, TravelClass.BUSINESS, "350.00")
                    )
                ),

                createBooking(
                    id = bookingId(3),
                    flightId = flightAf202,
                    travelDate = today,
                    createdByUsername = "passenger2",
                    createdByPassengerId = passenger2Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(2),
                    tickets = listOf(
                        ticket(4, passenger2Id, "3A", TravelClass.FIRST, "900.00"),
                        ticket(5, passenger3Id, "3B", TravelClass.FIRST, "900.00")
                    )
                ),

                createBooking(
                    id = bookingId(4),
                    flightId = flightTp999,
                    travelDate = today,
                    createdByUsername = "passenger3",
                    createdByPassengerId = passenger3Id,
                    status = BookingStatus.CANCELLED,
                    createdAt = LocalDateTime.now().minusDays(3),
                    tickets = listOf(
                        ticket(6, passenger3Id, null, TravelClass.PREMIUM_ECONOMY, "180.00")
                    )
                ),

                createBooking(
                    id = bookingId(5),
                    flightId = flightTp901,
                    travelDate = today.minusDays(45),
                    createdByUsername = "passenger1",
                    createdByPassengerId = passenger1Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(50),
                    tickets = listOf(
                        ticket(7, passenger1Id, "8A", TravelClass.ECONOMY, "95.00")
                    )
                ),

                createBooking(
                    id = bookingId(6),
                    flightId = flightTp902,
                    travelDate = today.minusDays(30),
                    createdByUsername = "passenger2",
                    createdByPassengerId = passenger2Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(35),
                    tickets = listOf(
                        ticket(8, passenger2Id, "14C", TravelClass.ECONOMY, "105.00")
                    )
                ),

                createBooking(
                    id = bookingId(7),
                    flightId = flightTp903,
                    travelDate = today.minusDays(20),
                    createdByUsername = "passenger3",
                    createdByPassengerId = passenger3Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(25),
                    tickets = listOf(
                        ticket(9, passenger3Id, "21F", TravelClass.ECONOMY, "130.00")
                    )
                ),

                createBooking(
                    id = bookingId(8),
                    flightId = flightAf901,
                    travelDate = today.minusDays(10),
                    createdByUsername = "passenger1",
                    createdByPassengerId = passenger1Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(15),
                    tickets = listOf(
                        ticket(10, passenger1Id, "4A", TravelClass.BUSINESS, "420.00"),
                        ticket(11, passenger3Id, "4B", TravelClass.BUSINESS, "420.00")
                    )
                ),

                createBooking(
                    id = bookingId(9),
                    flightId = flightTp904,
                    travelDate = today.minusDays(5),
                    createdByUsername = "passenger2",
                    createdByPassengerId = passenger2Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(9),
                    tickets = listOf(
                        ticket(12, passenger1Id, "18A", TravelClass.ECONOMY, "150.00"),
                        ticket(13, passenger2Id, "18B", TravelClass.ECONOMY, "150.00"),
                        ticket(14, passenger3Id, "18C", TravelClass.ECONOMY, "150.00")
                    )
                ),

                createBooking(
                    id = bookingId(10),
                    flightId = flightLh901,
                    travelDate = today.minusDays(60),
                    createdByUsername = "passenger2",
                    createdByPassengerId = passenger2Id,
                    status = BookingStatus.CHECKED_IN,
                    createdAt = LocalDateTime.now().minusDays(65),
                    tickets = listOf(
                        ticket(15, passenger2Id, "6A", TravelClass.BUSINESS, "480.00"),
                        ticket(16, passenger3Id, "6B", TravelClass.BUSINESS, "480.00")
                    )
                )
            )

            bookingRepository.saveAll(bookings)
        }
    }

    private fun createBooking(
        id: UUID,
        flightId: UUID,
        travelDate: LocalDate,
        createdByUsername: String,
        createdByPassengerId: UUID,
        status: BookingStatus,
        createdAt: LocalDateTime,
        tickets: List<TicketSeed>
    ): Booking {
        val booking = Booking(
            id = id,
            flightId = flightId,
            travelDate = travelDate,
            createdByUsername = createdByUsername,
            createdByPassengerId = createdByPassengerId,
            status = status,
            createdAt = createdAt
        )

        booking.tickets.addAll(
            tickets.map { ticket ->
                BookingTicket(
                    id = ticket.id,
                    booking = booking,
                    passengerId = ticket.passengerId,
                    seatNumber = ticket.seatNumber,
                    travelClass = ticket.travelClass,
                    pricePaid = ticket.pricePaid
                )
            }
        )

        return booking
    }

    private fun ticket(
        number: Int,
        passengerId: UUID,
        seatNumber: String?,
        travelClass: TravelClass,
        pricePaid: String
    ) = TicketSeed(
        id = ticketId(number),
        passengerId = passengerId,
        seatNumber = seatNumber,
        travelClass = travelClass,
        pricePaid = BigDecimal(pricePaid)
    )

    private fun bookingId(number: Int): UUID =
        UUID.fromString("50000000-0000-0000-0000-${number.toString().padStart(12, '0')}")

    private fun ticketId(number: Int): UUID =
        UUID.fromString("60000000-0000-0000-0000-${number.toString().padStart(12, '0')}")

    private data class TicketSeed(
        val id: UUID,
        val passengerId: UUID,
        val seatNumber: String?,
        val travelClass: TravelClass,
        val pricePaid: BigDecimal
    )
}