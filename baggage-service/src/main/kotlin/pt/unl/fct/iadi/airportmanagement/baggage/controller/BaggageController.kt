package pt.unl.fct.iadi.airportmanagement.baggage.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.*
import pt.unl.fct.iadi.airportmanagement.baggage.service.BaggageService
import java.util.UUID

@RestController
@RequestMapping("/baggages")
class BaggageController(
    private val baggageService: BaggageService
) : BaggageAPI {

    override fun getClaims(
        @RequestParam(required = false) passengerId: UUID?,
        @RequestParam(required = false) bookingId: UUID?,
        @RequestParam(required = false) flightId: UUID?
    ): ResponseEntity<List<BaggageClaimDTO>> {
        return ResponseEntity.ok(
            baggageService.getClaims(
                passengerId = passengerId,
                bookingId = bookingId,
                flightId = flightId
            )
        )
    }

    override fun getClaimById(@PathVariable id: UUID): ResponseEntity<BaggageClaimDTO> {
        return ResponseEntity.ok(baggageService.getClaimById(id))
    }

    override fun openClaim(
        @Valid @RequestBody request: OpenBaggageClaimRequest
    ): ResponseEntity<BaggageClaimDTO> {
        val claim = baggageService.openClaim(request)
        val location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(claim.id)
            .toUri()

        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(claim)
    }

    override fun getItemsForClaim(@PathVariable claimId: UUID): ResponseEntity<List<BaggageItemDTO>> {
        return ResponseEntity.ok(baggageService.getItemsForClaim(claimId))
    }

    override fun registerItem(
        @PathVariable claimId: UUID,
        @Valid @RequestBody request: RegisterBaggageItemRequest
    ): ResponseEntity<BaggageItemDTO> {
        val item = baggageService.registerItem(claimId, request)
        val location = ServletUriComponentsBuilder
            .fromCurrentContextPath()
            .path("/baggages/items/{id}")
            .buildAndExpand(item.id)
            .toUri()

        return ResponseEntity.status(HttpStatus.CREATED).location(location).body(item)
    }

    override fun issueReceipt(@PathVariable claimId: UUID): ResponseEntity<BaggageClaimDTO> {
        return ResponseEntity.ok(baggageService.issueReceipt(claimId))
    }

    override fun updateItemStatus(
        itemId: UUID,
        request: UpdateBaggageItemStatusRequest
    ): ResponseEntity<BaggageItemDTO> {
        return ResponseEntity.ok(baggageService.updateItemStatus(itemId, request))
    }
}
