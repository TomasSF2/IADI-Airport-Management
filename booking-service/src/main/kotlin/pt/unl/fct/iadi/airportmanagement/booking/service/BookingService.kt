package pt.unl.fct.iadi.airportmanagement.booking.service

import feign.FeignException
import org.slf4j.LoggerFactory
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.unl.fct.iadi.airportmanagement.booking.client.FlightClient
import pt.unl.fct.iadi.airportmanagement.booking.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.booking.client.PassengerClient
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.FlightStatus
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.JourneyDTO
import pt.unl.fct.iadi.airportmanagement.booking.client.dto.UpdateJourneyStatusRequest
import pt.unl.fct.iadi.airportmanagement.booking.controller.dto.*
import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingStatus
import pt.unl.fct.iadi.airportmanagement.booking.model.BookingTicket
import pt.unl.fct.iadi.airportmanagement.booking.repository.BookingRepository
import pt.unl.fct.iadi.airportmanagement.booking.security.BookingPrincipal
import java.util.UUID

@Service
class BookingService(
    private val bookingRepository: BookingRepository,
    private val flightClient: FlightClient,
    private val passengerClient: PassengerClient,
    private val journeyClient: JourneyClient
) {
    val logger = LoggerFactory.getLogger(BookingService::class.java)

    @Transactional(readOnly = true)
    fun getBookings(
        flightId: UUID?,
        passengerId: UUID?,
        passengerEmail: String?,
        status: BookingStatus?,
        travelDate: java.time.LocalDate?
    ): List<BookingDTO> {
        val resolvedPassengerId = if (!passengerEmail.isNullOrBlank()) {
            val passengers = try {
                passengerClient
                    .searchPassengers(name = null, email = passengerEmail)
            } catch (e: Exception) {
                logger.error("Error searching passengers by email", e)
                null
            }
            passengers?.firstOrNull()?.id
        } else {
            passengerId
        }

        val bookings = if (
            hasRole("ROLE_CHECKIN_AGENT") ||
            hasRole("ROLE_AIRPORT_ADMIN") ||
            hasRole("ROLE_BAGGAGE_HANDLER")
        ) {
            bookingRepository.searchBookings(
                flightId = flightId,
                passengerId = resolvedPassengerId,
                status = status,
                travelDate = travelDate
            )
        } else {
            val currentPassengerId = currentPassengerId()

            bookingRepository.findAssociatedWithPassenger(currentPassengerId)
                .filter {
                    booking -> flightId == null || booking.flightId == flightId
                }
                .filter {
                    booking -> status == null || booking.status == status
                }
                .filter {
                    booking -> travelDate == null || booking.travelDate.isEqual(travelDate)
                }
        }

        return bookings.map { it.toDTO() }
    }

    @Transactional(readOnly = true)
    fun getBookingById(id: UUID): BookingDTO {
        val booking = getBookingEntity(id)

        checkCanAccessBooking(booking)
        return booking.toDTO()
    }

    @Transactional
    fun createBooking(request: CreateBookingRequest): BookingDTO {
        val currentPassengerId = currentPassengerId()
        val currentUsername = currentUsername()

        val passengerIds = linkedSetOf(currentPassengerId)
        passengerIds.addAll(request.passengerIds)

        validateFlight(request.flightId)
        validatePassengers(passengerIds)

        val booking = Booking(
            flightId = request.flightId,
            travelDate = request.travelDate,
            createdByUsername = currentUsername,
            createdByPassengerId = currentPassengerId,
            status = BookingStatus.CONFIRMED
        )

        booking.tickets.addAll(
            passengerIds.map { passengerId ->
                BookingTicket(
                    id = UUID.randomUUID(),
                    booking = booking,
                    passengerId = passengerId,
                    seatNumber = null,
                    travelClass = request.travelClass,
                    pricePaid = request.pricePaid
                )
            }
        )

        val savedBooking = bookingRepository.save(booking)

        savedBooking.tickets.forEach { ticket ->
            journeyClient.createJourney(
                JourneyDTO(
                    bookingId = savedBooking.id!!,
                    passengerId = ticket.passengerId,
                    flightId = savedBooking.flightId,
                    travelDate = savedBooking.travelDate,
                )
            )
        }

        return savedBooking.toDTO()
    }

    @Transactional
    fun assignSeat(bookingId: UUID, ticketId: UUID, seatNumber: String): BookingDTO {
        val booking = getBookingEntity(bookingId)

        if (booking.status == BookingStatus.CANCELLED) {
            throw IllegalArgumentException("Cannot assign seat to a cancelled booking")
        }

        val ticket = booking.tickets.find { it.id == ticketId }
            ?: throw NoSuchElementException("Ticket not found in booking")

        val seatAlreadyTaken = bookingRepository.countSeatTakenOnFlightExcludingTicket(
            flightId = booking.flightId,
            seatNumber = seatNumber,
            ticketId = ticketId
        )
        if (seatAlreadyTaken > 0) {
            throw IllegalArgumentException("Seat $seatNumber is already taken on this flight")
        }

        ticket.seatNumber = seatNumber

        if (booking.tickets.all { it.seatNumber != null }) {
            booking.status = BookingStatus.CHECKED_IN
        }

        val savedBooking = bookingRepository.save(booking)

        journeyClient.updateJourneyByBookingAndPassenger(
            bookingId = bookingId,
            passengerId = ticket.passengerId,
            request = UpdateJourneyStatusRequest("CHECKED_IN")
        )

        return savedBooking.toDTO()
    }

    @Transactional
    fun cancelBooking(id: UUID): BookingDTO {
        val booking = getBookingEntity(id)
        val currentUsername = currentUsername()

        if (booking.createdByUsername != currentUsername) {
            throw IllegalAccessException("You can only cancel bookings you created")
        }

        if (booking.status != BookingStatus.CONFIRMED) {
            throw IllegalArgumentException("Only confirmed bookings can be cancelled")
        }

        booking.status = BookingStatus.CANCELLED

        val savedBooking = bookingRepository.save(booking)

        journeyClient.updateJourneysByBooking(
            bookingId = id,
            request = UpdateJourneyStatusRequest("CANCELLED")
        )

        return savedBooking.toDTO()
    }

    private fun validateFlight(flightId: UUID) {
        val flight = try {
            flightClient.getFlightById(flightId)
        } catch (e: FeignException.NotFound) {
            throw NoSuchElementException("Flight not found", e)
        } catch (e: FeignException) {
            throw IllegalStateException("Could not verify flight with flight-service", e)
        }

        if (flight.status == FlightStatus.CANCELLED) {
            throw IllegalArgumentException("Cannot create booking for a cancelled flight")
        }
    }

    private fun validatePassengers(passengerIds: Collection<UUID>) {
        val missingPassengerIds = mutableListOf<UUID>()

        passengerIds.forEach { passengerId ->
            try {
                passengerClient.getPassengerById(passengerId)
            } catch (e: FeignException.NotFound) {
                missingPassengerIds.add(passengerId)
            } catch (e: FeignException) {
                throw IllegalStateException("Could not verify passengers with user-service", e)
            }
        }

        if (missingPassengerIds.isNotEmpty()) {
            throw NoSuchElementException(
                "Passenger not found"
            )
        }
    }

    private fun currentPassengerId(): UUID {
        val principal = currentPrincipal()
        return principal.passengerId
            ?: throw IllegalAccessException("Passenger account has no passenger profile")
    }

    private fun currentUsername(): String {
        return currentPrincipal().username
    }

    private fun currentPrincipal(): BookingPrincipal {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalAccessException("Authentication required")

        return authentication.principal as? BookingPrincipal
            ?: throw IllegalAccessException("Invalid authentication principal")
    }

    private fun getBookingEntity(id: UUID): Booking {
        return bookingRepository.findById(id)
            .orElseThrow { NoSuchElementException("Booking not found") }
    }

    private fun checkCanAccessBooking(booking: Booking) {
        if (
            hasRole("ROLE_CHECKIN_AGENT") ||
            hasRole("ROLE_AIRPORT_ADMIN") ||
            hasRole("ROLE_BAGGAGE_HANDLER")
        ) {
            return
        }

        val currentPassengerId = currentPassengerId()
        val isAssociated = booking.tickets.any { it.passengerId == currentPassengerId }
        if (!isAssociated) {
            throw IllegalAccessException("You can only access bookings you are associated with")
        }
    }

    private fun hasRole(role: String): Boolean {
        val authentication = SecurityContextHolder.getContext().authentication ?: return false
        return authentication.authorities.any { it.authority == role }
    }
}