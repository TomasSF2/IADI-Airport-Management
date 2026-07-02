package pt.unl.fct.iadi.airportmanagement.flight.controller.dto

import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import org.springframework.format.annotation.DateTimeFormat
import java.time.DayOfWeek
import java.time.LocalTime

data class FlightScheduleDTO(
    @field:NotNull(message = "Planned departure is required")
    @field:DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    var plannedDeparture: LocalTime,

    @field:NotNull(message = "Planned arrival is required")
    @field:DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    var plannedArrival: LocalTime,

    @field:NotEmpty(message = "At least one day of operation is required")
    val daysOfOperations: Set<DayOfWeek>
)
