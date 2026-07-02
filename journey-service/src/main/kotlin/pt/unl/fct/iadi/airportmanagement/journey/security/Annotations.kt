package pt.unl.fct.iadi.airportmanagement.journey.security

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
@PreAuthorize("hasAnyRole('CHECKIN_AGENT', 'BAGGAGE_HANDLER')")
annotation class IsCheckinAgentOrBaggageHandler

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasRole('AIRPORT_ADMIN')")
annotation class IsAirportAdmin

@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
@PreAuthorize("hasAnyRole('CHECKIN_AGENT', 'AIRPORT_ADMIN')")
annotation class IsCheckinAgentOrAdmin
