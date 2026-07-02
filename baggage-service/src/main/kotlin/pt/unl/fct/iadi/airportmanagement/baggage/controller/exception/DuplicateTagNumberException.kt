package pt.unl.fct.iadi.airportmanagement.baggage.controller.exception

class DuplicateTagNumberException(
    message: String = "A baggage item with this tag number already exists"
) : RuntimeException(message)
