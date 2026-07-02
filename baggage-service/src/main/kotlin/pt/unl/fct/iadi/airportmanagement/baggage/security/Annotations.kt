package pt.unl.fct.iadi.airportmanagement.baggage.security

import org.springframework.security.access.prepost.PreAuthorize

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('AIRLINE_REPRESENTATIVE')")
annotation class IsAirlineRepresentative

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('PASSENGER')")
annotation class IsPassenger

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('BAGGAGE_HANDLER')")
annotation class IsBaggageHandler

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('PASSENGER', 'BAGGAGE_HANDLER')")
annotation class IsPassengerOrBaggageHandler

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('PASSENGER', 'CHECKIN_AGENT')")
annotation class IsPassengerOrCheckinAgent

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('PASSENGER', 'CHECKIN_AGENT', 'AIRPORT_ADMIN')")
annotation class IsPassengerOrCheckinAgentOrAdmin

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
@PreAuthorize("hasAnyRole('CHECKIN_AGENT', 'AIRPORT_ADMIN')")
annotation class IsCheckinAgentOrAdmin
