package pt.unl.fct.iadi.airportmanagement.baggage.controller.dto

import pt.unl.fct.iadi.airportmanagement.baggage.model.BaggageItem
import pt.unl.fct.iadi.airportmanagement.baggage.model.ItemStatus
import java.util.UUID

data class BaggageItemDTO(
    val id: UUID?,
    val claimId: UUID?,
    val tagNumber: String,
    val status: ItemStatus
)

fun BaggageItem.toDTO(includeClaim: Boolean = true): BaggageItemDTO = BaggageItemDTO(
    id = id,
    claimId = if (includeClaim) claim.id else null,
    tagNumber = tagNumber,
    status = status
)
