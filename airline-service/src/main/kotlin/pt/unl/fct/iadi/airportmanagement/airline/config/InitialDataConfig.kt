package pt.unl.fct.iadi.airportmanagement.airline.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import pt.unl.fct.iadi.airportmanagement.airline.model.Airline
import pt.unl.fct.iadi.airportmanagement.airline.repository.AircraftTypeRepository
import pt.unl.fct.iadi.airportmanagement.airline.repository.AirlineRepository
import java.util.UUID

@Configuration
class InitialDataConfig {

    @Bean
    fun initDatabase(
        airlineRepository: AirlineRepository,
        aircraftTypeRepository: AircraftTypeRepository
    ) = CommandLineRunner {

        if (airlineRepository.count() == 0L) {
            val tap = Airline(
                iataCode = "TP",
                name = "TAP Air Portugal"
            )

            val airFrance = Airline(
                iataCode = "AF",
                name = "Air France"
            )

            val lufthansa = Airline(
                iataCode = "LH",
                name = "Lufthansa"
            )

            airlineRepository.saveAll(
                listOf(
                    tap,
                    airFrance,
                    lufthansa
                )
            )

            aircraftTypeRepository.saveAll(
                listOf(
                    AircraftType(
                        id = UUID.fromString("20000000-0000-0000-0000-000000000001"),
                        modelName = "Airbus A320",
                        airline = tap
                    ),
                    AircraftType(
                        id = UUID.fromString("20000000-0000-0000-0000-000000000002"),
                        modelName = "Airbus A330",
                        airline = tap
                    ),
                    AircraftType(
                        id = UUID.fromString("20000000-0000-0000-0000-000000000003"),
                        modelName = "Boeing 777",
                        airline = airFrance
                    ),
                    AircraftType(
                        id = UUID.fromString("20000000-0000-0000-0000-000000000004"),
                        modelName = "Airbus A350",
                        airline = airFrance
                    ),
                    AircraftType(
                        id = UUID.fromString("20000000-0000-0000-0000-000000000005"),
                        modelName = "Boeing 747",
                        airline = lufthansa
                    )
                )
            )
        }
    }
}