package pt.unl.fct.iadi.airportmanagement.baggage.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import pt.unl.fct.iadi.airportmanagement.baggage.controller.dto.*
import pt.unl.fct.iadi.airportmanagement.baggage.security.IsBaggageHandler
import pt.unl.fct.iadi.airportmanagement.baggage.security.IsPassenger
import pt.unl.fct.iadi.airportmanagement.baggage.security.IsPassengerOrBaggageHandler
import java.util.*

@Tag(name = "Baggages", description = "Baggage tracking API")
interface BaggageAPI {

    @IsPassengerOrBaggageHandler
    @Operation(
        summary = "Get all baggage claims",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Get all baggage claims",
        ),
    )
    @RequestMapping(
        value = ["/claims"],
        produces = ["application/json"],
        method = [RequestMethod.GET],
    )
    fun getClaims(
        @RequestParam(required = false) passengerId: UUID?,
        @RequestParam(required = false) bookingId: UUID?,
        @RequestParam(required = false) flightId: UUID?
    ): ResponseEntity<List<BaggageClaimDTO>>

    @IsPassengerOrBaggageHandler
    @Operation(
        summary = "Get baggage claim by id",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Get baggage claim by id",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Baggage not found",
        )
    )
    @RequestMapping(
        value = ["/claims/{id}"],
        produces = ["application/json"],
        method = [RequestMethod.GET],
    )
    fun getClaimById(@PathVariable id: UUID): ResponseEntity<BaggageClaimDTO>

    @IsPassenger
    @Operation(
        summary = "Create baggage claim",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Create baggage claim",
        ),
        ApiResponse(
            responseCode = "400",
            description = "Bad request",
        ),
        ApiResponse(
            responseCode = "409",
            description = "Conflict",
        )
    )
    @RequestMapping(
        value = ["/claims"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.POST],
    )
    fun openClaim(
        @Valid @RequestBody request: OpenBaggageClaimRequest
    ): ResponseEntity<BaggageClaimDTO>

    @IsPassengerOrBaggageHandler
    @Operation(
        summary = "Get items from a claim",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Get items from a claim",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Not found",
        )
    )
    @RequestMapping(
        value = ["/claims/{claimId}/items"],
        produces = ["application/json"],
        method = [RequestMethod.GET],
    )
    fun getItemsForClaim(@PathVariable claimId: UUID): ResponseEntity<List<BaggageItemDTO>>

    @IsPassenger
    @Operation(
        summary = "Register item in a claim",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Register item in a claim",
        ),
        ApiResponse(
            responseCode = "400",
            description = "Bad request",
        ),
        ApiResponse(
            responseCode = "404",
            description = "Not found",
        )
    )
    @RequestMapping(
        value = ["/claims/{claimId}/items"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.POST],
    )
    fun registerItem(
        @PathVariable claimId: UUID,
        @Valid @RequestBody request: RegisterBaggageItemRequest
    ): ResponseEntity<BaggageItemDTO>

    @IsBaggageHandler
    @Operation(
        summary = "Issue receipt for a claim",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Issue receipt for a claim",
        )
    )
    @RequestMapping(
        value = ["/claims/{claimId}/receipt"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH],
    )
    fun issueReceipt(@PathVariable claimId: UUID): ResponseEntity<BaggageClaimDTO>

    @IsBaggageHandler
    @Operation(
        summary = "Update item status in a claim",
    )
    @ApiResponses(
        ApiResponse(
            responseCode = "200",
            description = "Update item status in a claim",
        )
    )
    @RequestMapping(
        value = ["/items/{itemId}/status"],
        consumes = ["application/json"],
        produces = ["application/json"],
        method = [RequestMethod.PATCH],
    )
    @PatchMapping("/items/{itemId}/status")
    fun updateItemStatus(
        @PathVariable itemId: UUID,
        @Valid @RequestBody request: UpdateBaggageItemStatusRequest
    ): ResponseEntity<BaggageItemDTO>
}
