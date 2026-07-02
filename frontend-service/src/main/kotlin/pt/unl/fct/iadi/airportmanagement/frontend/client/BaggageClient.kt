package pt.unl.fct.iadi.airportmanagement.frontend.client

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BaggageClaimDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.BaggageItemDTO
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.OpenBaggageClaimRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.RegisterBaggageItemRequest
import pt.unl.fct.iadi.airportmanagement.frontend.client.dto.UpdateBaggageItemStatusRequest
import java.util.UUID

@FeignClient(name = "baggage-service", url = "\${api.gateway.url}")
interface BaggageClient {

    @GetMapping("/baggages/claims")
    fun getClaims(
        @RequestParam(required = false) passengerId: UUID? = null,
        @RequestParam(required = false) bookingId: UUID? = null,
        @RequestParam(required = false) flightId: UUID? = null
    ): List<BaggageClaimDTO>

    @GetMapping("/baggages/claims/{id}")
    fun getClaimById(@PathVariable id: UUID): BaggageClaimDTO

    @PostMapping("/baggages/claims")
    fun openClaim(@RequestBody request: OpenBaggageClaimRequest): BaggageClaimDTO

    @GetMapping("/baggages/claims/{claimId}/items")
    fun getItemsForClaim(@PathVariable claimId: UUID): List<BaggageItemDTO>

    @PostMapping("/baggages/claims/{claimId}/items")
    fun registerItem(
        @PathVariable claimId: UUID,
        @RequestBody request: RegisterBaggageItemRequest
    ): BaggageItemDTO

    @PatchMapping("/baggages/items/{itemId}/status")
    fun updateItemStatus(
        @PathVariable itemId: UUID,
        @RequestBody request: UpdateBaggageItemStatusRequest
    ): BaggageItemDTO
}