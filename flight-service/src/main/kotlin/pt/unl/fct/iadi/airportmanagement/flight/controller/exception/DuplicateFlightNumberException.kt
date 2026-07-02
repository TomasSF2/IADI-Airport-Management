package pt.unl.fct.iadi.airportmanagement.flight.controller.exception

class DuplicateFlightNumberException (
    message: String = "A flight with this flight number already exists"
): RuntimeException(message)