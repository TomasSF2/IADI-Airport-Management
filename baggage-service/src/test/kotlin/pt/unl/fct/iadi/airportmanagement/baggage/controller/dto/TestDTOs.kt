package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import org.junit.jupiter.api.Test
import pt.unl.fct.iadi.airportmanagement.baggage.model.*
import java.time.LocalDateTime
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TestDTOs {

    @Test
    fun `BaggageItem toDTO should map correctly`() {
        val claim = BaggageClaim(id = UUID.randomUUID(), passengerId = UUID.randomUUID(), bookingId = UUID.randomUUID(), flightId = UUID.randomUUID())
        val item = BaggageItem(id = UUID.randomUUID(), claim = claim, tagNumber = "TAG1", status = ItemStatus.REGISTERED)
        
        val dto = item.toDTO()
        
        assertEquals(item.id, dto.id)
        assertEquals(claim.id, dto.claimId)
        assertEquals(item.tagNumber, dto.tagNumber)
        assertEquals(item.status, dto.status)
    }

    @Test
    fun `BaggageItem toDTO without claim should map correctly`() {
        val claim = BaggageClaim(id = UUID.randomUUID(), passengerId = UUID.randomUUID(), bookingId = UUID.randomUUID(), flightId = UUID.randomUUID())
        val item = BaggageItem(id = UUID.randomUUID(), claim = claim, tagNumber = "TAG1", status = ItemStatus.REGISTERED)
        
        val dto = item.toDTO(includeClaim = false)
        
        assertNull(dto.claimId)
    }

    @Test
    fun `BaggageClaim toDTO should map correctly`() {
        val claim = BaggageClaim(
            id = UUID.randomUUID(), 
            passengerId = UUID.randomUUID(), 
            bookingId = UUID.randomUUID(), 
            flightId = UUID.randomUUID(),
            receiptIssued = true,
            createdAt = LocalDateTime.now()
        )
        val item = BaggageItem(id = UUID.randomUUID(), claim = claim, tagNumber = "TAG1", status = ItemStatus.REGISTERED)
        claim.items.add(item)
        
        val dto = claim.toDTO(includeItems = true)
        
        assertEquals(claim.id, dto.id)
        assertEquals(claim.passengerId, dto.passengerId)
        assertEquals(claim.bookingId, dto.bookingId)
        assertEquals(claim.flightId, dto.flightId)
        assertEquals(claim.receiptIssued, dto.receiptIssued)
        assertEquals(1, dto.items.size)
    }

    @Test
    fun `HandlingZone toDTO should map correctly`() {
        val zone = HandlingZone(id = UUID.randomUUID(), terminal = "T1", zoneType = "CHECK-IN")
        val dto = zone.toDTO()
        
        assertEquals(zone.id, dto.id)
        assertEquals(zone.terminal, dto.terminal)
        assertEquals(zone.zoneType, dto.zoneType)
    }
}
