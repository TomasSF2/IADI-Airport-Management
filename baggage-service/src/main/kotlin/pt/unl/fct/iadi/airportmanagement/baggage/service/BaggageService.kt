package pt.unl.fct.iadi.airportmanagement.baggage.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import pt.unl.fct.iadi.airportmanagement.baggage.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.PassengerClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.BookingStatus
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.UpdateJourneyStatusRequest
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.*
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateBaggageClaimException
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateTagNumberException
import pt.unl.fct.iadi.airportmanagement.baggage.model.*
import pt.unl.fct.iadi.airportmanagement.baggage.repository.*
import pt.unl.fct.iadi.airportmanagement.baggage.security.CustomAuthenticationDetails
import java.util.UUID

@Service
class BaggageService(
    private val baggageClaimRepository: BaggageClaimRepository,
    private val baggageItemRepository: BaggageItemRepository,
    private val handlingZoneRepository: HandlingZoneRepository,
    private val lostAndFoundReportRepository: LostAndFoundReportRepository,
    private val bookingClient: BookingClient,
    private val passengerClient: PassengerClient,
    private val journeyClient: JourneyClient
) {

    @Transactional(readOnly = true)
    fun getClaims(passengerId: UUID?, bookingId: UUID?, flightId: UUID?): List<BaggageClaimDTO> {
        val claims = if (hasRole("ROLE_PASSENGER")) {
            baggageClaimRepository.searchClaims(
                passengerId = currentPassengerId(),
                bookingId = bookingId,
                flightId = flightId
            )
        } else {
            baggageClaimRepository.searchClaims(
                passengerId = passengerId,
                bookingId = bookingId,
                flightId = flightId
            )
        }

        return claims.map { it.toDTO() }
    }

    @Transactional(readOnly = true)
    fun getClaimById(id: UUID): BaggageClaimDTO {
        val claim = getClaimEntity(id)
        checkCanAccessClaim(claim)
        return claim.toDTO()
    }

    @Transactional
    fun openClaim(request: OpenBaggageClaimRequest): BaggageClaimDTO {
        passengerClient.getPassengerById(request.passengerId)

        val booking = bookingClient.getBookingById(request.bookingId)

        if (booking.status == BookingStatus.CANCELLED) {
            throw IllegalArgumentException("Cannot open a baggage claim for a cancelled booking")
        }

        if (booking.status != BookingStatus.CHECKED_IN) {
            throw IllegalArgumentException("Baggage claims can only be opened after check-in")
        }

        if (booking.flightId != request.flightId) {
            throw IllegalArgumentException("Flight id does not match the booking")
        }

        if (booking.passengerIds.none { it == request.passengerId }) {
            throw IllegalArgumentException("Passenger is not associated with this booking")
        }

        if (baggageClaimRepository.existsByBookingIdAndPassengerId(request.bookingId, request.passengerId)) {
            throw DuplicateBaggageClaimException()
        }

        val claim = BaggageClaim(
            passengerId = request.passengerId,
            bookingId = request.bookingId,
            flightId = request.flightId,
            receiptIssued = false
        )

        return baggageClaimRepository.save(claim).toDTO()
    }

    @Transactional(readOnly = true)
    fun getItemsForClaim(claimId: UUID): List<BaggageItemDTO> {
        val claim = getClaimEntity(claimId)
        checkCanAccessClaim(claim)
        return baggageItemRepository.findByClaimIdOrderByTagNumber(claimId).map { it.toDTO() }
    }

    @Transactional
    fun registerItem(claimId: UUID, request: RegisterBaggageItemRequest): BaggageItemDTO {
        val claim = getClaimEntity(claimId)

        if (claim.receiptIssued) {
            throw IllegalArgumentException("Cannot register more items after the receipt has been issued")
        }

        val normalizedTag = request.tagNumber.trim().uppercase()
        if (normalizedTag.isBlank()) {
            throw IllegalArgumentException("Tag number is required")
        }

        if (baggageItemRepository.existsByTagNumberIgnoreCase(normalizedTag)) {
            throw DuplicateTagNumberException()
        }

        val item = BaggageItem(
            claim = claim,
            tagNumber = normalizedTag,
            status = ItemStatus.REGISTERED
        )

        claim.items.add(item)
        return baggageItemRepository.save(item).toDTO()
    }

    @Transactional
    fun issueReceipt(claimId: UUID): BaggageClaimDTO {
        val claim = getClaimEntity(claimId)

        if (claim.receiptIssued) {
            return claim.toDTO()
        }

        if (claim.items.isEmpty()) {
            throw IllegalArgumentException("Cannot issue a receipt without registered baggage items")
        }

        claim.receiptIssued = true
        val savedClaim = baggageClaimRepository.save(claim)

        journeyClient.updateJourneyByBookingAndPassenger(
            bookingId = savedClaim.bookingId,
            passengerId = savedClaim.passengerId,
            request = UpdateJourneyStatusRequest("BAGGAGE_DROPPED")
        )

        return savedClaim.toDTO()
    }

    @Transactional
    fun updateItemStatus(itemId: UUID, request: UpdateBaggageItemStatusRequest): BaggageItemDTO {
        val item = getBaggageItemEntity(itemId)
        val claim = item.claim

        item.status = request.status

        if (request.status == ItemStatus.DROPPED) {
            val allItemsDropped = claim.items.isNotEmpty() &&
                    claim.items.all { claimItem ->
                        claimItem.id == item.id || claimItem.status == ItemStatus.DROPPED
                    }

            if (allItemsDropped) {
                if (!claim.receiptIssued) {
                    claim.receiptIssued = true
                    baggageClaimRepository.save(claim)
                }

                journeyClient.updateJourneyByBookingAndPassenger(
                    bookingId = claim.bookingId,
                    passengerId = claim.passengerId,
                    request = UpdateJourneyStatusRequest("BAGGAGE_DROPPED")
                )
            }
        }

        if (request.status == ItemStatus.CLAIMED) {
            val allItemsCollected = claim.items.all { claimItem ->
                claimItem.id == item.id || claimItem.status == ItemStatus.CLAIMED
            }

            if (allItemsCollected) {
                journeyClient.updateJourneyByBookingAndPassenger(
                    bookingId = claim.bookingId,
                    passengerId = claim.passengerId,
                    request = UpdateJourneyStatusRequest("COMPLETED")
                )
            }
        }

        return baggageItemRepository.save(item).toDTO()
    }

    private fun getClaimEntity(id: UUID): BaggageClaim = baggageClaimRepository.findById(id)
        .orElseThrow { NoSuchElementException("Baggage claim not found") }

    private fun getBaggageItemEntity(id: UUID): BaggageItem = baggageItemRepository.findById(id)
        .orElseThrow { NoSuchElementException("Baggage item not found") }

    private fun checkCanAccessClaim(claim: BaggageClaim) {
        if (hasRole("ROLE_PASSENGER") && claim.passengerId != currentPassengerId()) {
            throw IllegalAccessException("You can only access your own baggage claims")
        }
    }

    private fun currentPassengerId(): UUID {
        val authentication = SecurityContextHolder.getContext().authentication
            ?: throw IllegalAccessException("Authentication required")

        val details = authentication.details as? CustomAuthenticationDetails
            ?: throw IllegalAccessException("Invalid authentication details")

        return details.passengerId
            ?: throw IllegalAccessException("Passenger account has no passenger profile")
    }

    private fun hasRole(role: String): Boolean {
        val authentication = SecurityContextHolder.getContext().authentication
        return authentication?.authorities?.any { it.authority == role } == true
    }
}
