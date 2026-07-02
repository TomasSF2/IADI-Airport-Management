package pt.unl.fct.iadi.airportmanagement.baggage.controller.exception

class DuplicateBaggageClaimException(
    message: String = "A baggage claim already exists for this passenger and booking"
) : RuntimeException(message)
