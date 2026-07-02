package pt.unl.fct.iadi.airportmanagement.journey.controller.exception

class DuplicateJourneyException (
    message: String = "This journey already exists"
): RuntimeException(message)