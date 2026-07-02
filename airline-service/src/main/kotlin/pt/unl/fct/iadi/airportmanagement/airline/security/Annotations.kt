package pt.unl.fct.iadi.airportmanagement.airline.security

import org.springframework.security.access.prepost.PreAuthorize

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('AIRLINE_REPRESENTATIVE')")
annotation class IsAirlineRepresentative

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("#flightDTO.airlineIataCode == authentication.details.airlineIataCode")
annotation class IsAirlineRepresentativeForCorrectAirline

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('PASSENGER', 'AIRLINE_REPRESENTATIVE', 'AIRPORT_ADMIN')")
annotation class IsPassengerOrAirlineRepresentativeOrAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('PASSENGER')")
annotation class IsPassenger

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('CHECKIN_AGENT')")
annotation class IsCheckinAgent

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('AIRPORT_ADMIN')")
annotation class IsAirportAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('PASSENGER', 'AIRLINE_REPRESENTATIVE', 'CHECKIN_AGENT', 'AIRPORT_ADMIN')")
annotation class IsAuthenticatedUser
