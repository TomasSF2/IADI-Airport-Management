package pt.unl.fct.iadi.airportmanagement.baggage.service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.baggage.client.BookingClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.JourneyClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.PassengerClient
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.BookingDTO
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.BookingStatus
import pt.unl.fct.iadi.airportmanagement.baggage.client.dto.TravelClass
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.OpenBaggageClaimRequest
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.RegisterBaggageItemRequest
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.UpdateBaggageItemStatusRequest
import pt.unl.fct.iadi.airportmanagement.baggage.controller.exception.DuplicateTagNumberException
import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageClaim
import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageItem
import pt.unl.fct.iadi.airportmanagement.baggage.model.HandlingZone
import pt.unl.fct.iadi.airportmanagement.baggage.model.ItemStatus
import pt.unl.fct.iadi.airportmanagement.baggage.repository.BaggageClaimRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.BaggageItemRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.HandlingZoneRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.LostAndFoundReportRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class TestBaggageService {

    private val baggageClaimRepository = mock<BaggageClaimRepository>()
    private val baggageItemRepository = mock<BaggageItemRepository>()
    private val handlingZoneRepository = mock<HandlingZoneRepository>()
    private val lostAndFoundReportRepository = mock<LostAndFoundReportRepository>()
    private val bookingClient = mock<BookingClient>()
    private val passengerClient = mock<PassengerClient>()
    private val journeyClient = mock<JourneyClient>()

    private lateinit var baggageService: BaggageService

    @BeforeEach
    fun setup() {
        baggageService = BaggageService(
            baggageClaimRepository,
            baggageItemRepository,
            handlingZoneRepository,
            lostAndFoundReportRepository,
            bookingClient,
            passengerClient,
            journeyClient
        )
    }

    @Test
    fun `getClaims should return all claims when not a passenger`() {
        val passengerId = UUID.randomUUID()
        val claim = BaggageClaim(passengerId = passengerId, bookingId = UUID.randomUUID(), flightId = UUID.randomUUID())
        
        whenever(baggageClaimRepository.searchClaims(
            anyOrNull(), anyOrNull(), anyOrNull())
        )
            .thenReturn(listOf(claim))

        val result = baggageService.getClaims(null, null, null)

        assertEquals(1, result.size)
        verify(baggageClaimRepository).searchClaims(null, null, null)
    }

    @Test
    fun `openClaim should save a new claim when request is valid`() {
        val passengerId = UUID.randomUUID()
        val bookingId = UUID.randomUUID()
        val flightId = UUID.randomUUID()
        val request = OpenBaggageClaimRequest(passengerId, bookingId, flightId)
        
        val booking = BookingDTO(
            id = bookingId,
            passengerIds = setOf(passengerId),
            flightId = flightId,
            status = BookingStatus.CHECKED_IN,
            travelDate = LocalDate.now(),
            createdByUsername = "user",
            createdByPassengerId = passengerId,
            createdAt = LocalDateTime.now(),
            tickets = emptyList()
        )

        whenever(bookingClient.getBookingById(bookingId)).thenReturn(booking)
        whenever(baggageClaimRepository.existsByBookingIdAndPassengerId(bookingId, passengerId)).thenReturn(false)
        whenever(baggageClaimRepository.save(any<BaggageClaim>())).thenAnswer { it.arguments[0] as BaggageClaim }

        val result = baggageService.openClaim(request)

        assertNotNull(result)
        assertEquals(passengerId, result.passengerId)
        verify(baggageClaimRepository).save(any<BaggageClaim>())
    }

    @Test
    fun `openClaim should throw exception when booking is cancelled`() {
        val bookingId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val request = OpenBaggageClaimRequest(passengerId, bookingId, UUID.randomUUID())
        
        val booking = BookingDTO(
            id = bookingId,
            passengerIds = setOf(passengerId),
            flightId = UUID.randomUUID(),
            status = BookingStatus.CANCELLED,
            travelDate = LocalDate.now(),
            createdByUsername = "user",
            createdByPassengerId = passengerId,
            createdAt = LocalDateTime.now(),
            tickets = emptyList()
        )

        whenever(bookingClient.getBookingById(bookingId)).thenReturn(booking)

        assertThrows(IllegalArgumentException::class.java) {
            baggageService.openClaim(request)
        }
    }

    @Test
    fun `registerItem should add item to claim when valid`() {
        val claimId = UUID.randomUUID()
        val claim = BaggageClaim(id = claimId, passengerId = UUID.randomUUID(), bookingId = UUID.randomUUID(), flightId = UUID.randomUUID())
        val request = RegisterBaggageItemRequest("TAG123")

        whenever(baggageClaimRepository.findById(claimId))
            .thenReturn(Optional.of(claim))
        whenever(baggageItemRepository.existsByTagNumberIgnoreCase("TAG123"))
            .thenReturn(false)
        whenever(baggageItemRepository.save(any<BaggageItem>())).thenAnswer {
            val item = it.arguments[0] as BaggageItem
            item.id = UUID.randomUUID()
            item
        }

        val result = baggageService.registerItem(claimId, request)

        assertEquals("TAG123", result.tagNumber)
        verify(baggageItemRepository).save(any<BaggageItem>())
    }

    @Test
    fun `registerItem should throw exception when tag number is duplicate`() {
        val claimId = UUID.randomUUID()
        val claim = BaggageClaim(id = claimId, passengerId = UUID.randomUUID(), bookingId = UUID.randomUUID(), flightId = UUID.randomUUID())
        val request = RegisterBaggageItemRequest("TAG123")

        whenever(baggageClaimRepository.findById(claimId)).thenReturn(Optional.of(claim))
        whenever(baggageItemRepository.existsByTagNumberIgnoreCase("TAG123")).thenReturn(true)

        assertThrows(DuplicateTagNumberException::class.java) {
            baggageService.registerItem(claimId, request)
        }
    }

    @Test
    fun `issueReceipt should mark claim as issued and update journey`() {
        val claimId = UUID.randomUUID()
        val bookingId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val claim = BaggageClaim(
            id = claimId,
            passengerId = passengerId,
            bookingId = bookingId,
            flightId = UUID.randomUUID(),
            createdAt = LocalDateTime.now()
        )
        val item = BaggageItem(tagNumber = "TAG123", status = ItemStatus.REGISTERED, claim = claim)
        claim.items.add(item)

        whenever(baggageClaimRepository.findById(claimId)).thenReturn(Optional.of(claim))
        whenever(baggageClaimRepository.save(
            any<BaggageClaim>())).thenAnswer {
                it.arguments[0] as BaggageClaim
        }

        val result = baggageService.issueReceipt(claimId)

        assertTrue(result.receiptIssued)
        verify(journeyClient).updateJourneyByBookingAndPassenger(
            eq(bookingId),
            eq(passengerId),
            any()
        )
    }

    @Test
    fun `updateItemStatus should update status and trigger journey update when all items are dropped`() {
        val itemId = UUID.randomUUID()
        val bookingId = UUID.randomUUID()
        val passengerId = UUID.randomUUID()
        val claim = BaggageClaim(
            passengerId = passengerId,
            bookingId = bookingId,
            flightId = UUID.randomUUID(),
            receiptIssued = true,
            createdAt = LocalDateTime.now()
        )
        val item = BaggageItem(id = itemId, claim = claim, tagNumber = "TAG1", status = ItemStatus.REGISTERED)
        claim.items.add(item)

        whenever(baggageItemRepository.findById(itemId)).thenReturn(Optional.of(item))
        whenever(baggageItemRepository.save(any<BaggageItem>()))
            .thenAnswer { it.arguments[0] as BaggageItem }

        val request = UpdateBaggageItemStatusRequest(ItemStatus.DROPPED)
        val result = baggageService.updateItemStatus(itemId, request)

        assertEquals(ItemStatus.DROPPED, result.status)
        verify(journeyClient).updateJourneyByBookingAndPassenger(
            eq(bookingId),
            eq(passengerId),
            any()
        )
    }
}
