package pt.unl.fct.iadi.airportmanagement.booking.security

import org.springframework.security.access.prepost.PreAuthorize

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAuthority('ROLE_AIRLINE_REPRESENTATIVE')")
annotation class IsAirlineRepresentative

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAuthority('ROLE_AIRPORT_ADMIN') or (hasAuthority('ROLE_AIRLINE_REPRESENTATIVE') and #flightDTO.airlineIataCode == principal.airlineIataCode)")
annotation class IsAirlineRepresentativeForCorrectAirline

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyAuthority('ROLE_PASSENGER', 'ROLE_AIRLINE_REPRESENTATIVE', 'ROLE_AIRPORT_ADMIN')")
annotation class IsPassengerOrAirlineRepresentativeOrAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAuthority('ROLE_PASSENGER')")
annotation class IsPassenger

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyAuthority('ROLE_CHECKIN_AGENT', 'ROLE_AIRPORT_ADMIN')")
annotation class IsCheckinAgentOrAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAuthority('ROLE_AIRPORT_ADMIN')")
annotation class IsAirportAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyAuthority('ROLE_PASSENGER', 'ROLE_AIRLINE_REPRESENTATIVE', 'ROLE_CHECKIN_AGENT', 'ROLE_AIRPORT_ADMIN', 'ROLE_BAGGAGE_HANDLER')")
annotation class IsAuthenticatedUser
