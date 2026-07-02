package pt.unl.fct.iadi.airportmanagement.user.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser
import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import pt.unl.fct.iadi.airportmanagement.user.model.TravelDocument
import pt.unl.fct.iadi.airportmanagement.user.model.UserRole
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository
import pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository
import java.util.UUID

@Configuration
class InitialDataConfig {

    @Bean
    fun initUsers(
        userRepository: UserRepository,
        passengerRepository: PassengerRepository,
        passwordEncoder: PasswordEncoder
    ) = CommandLineRunner {

        if (userRepository.count() == 0L) {
            val password = passwordEncoder.encode("password")

            // Administrators
            userRepository.save(
                AppUser(
                    username = "admin",
                    passwordHash = password,
                    role = UserRole.ROLE_AIRPORT_ADMIN
                )
            )

            // Airline Representatives
            userRepository.save(
                AppUser(
                    username = "airline_rep1",
                    passwordHash = password,
                    role = UserRole.ROLE_AIRLINE_REPRESENTATIVE,
                    airlineIataCode = "TP"
                )
            )
            userRepository.save(
                AppUser(
                    username = "airline_rep2",
                    passwordHash = password,
                    role = UserRole.ROLE_AIRLINE_REPRESENTATIVE,
                    airlineIataCode = "AF"
                )
            )

            // Check-in Agents
            userRepository.save(
                AppUser(
                    username = "agent1",
                    passwordHash = password,
                    role = UserRole.ROLE_CHECKIN_AGENT
                )
            )
            userRepository.save(
                AppUser(
                    username = "agent2",
                    passwordHash = password,
                    role = UserRole.ROLE_CHECKIN_AGENT
                )
            )

            //Baggage Handler
            userRepository.save(
                AppUser(
                    username = "baggage_hdl",
                    passwordHash = password,
                    role = UserRole.ROLE_BAGGAGE_HANDLER
                )
            )

            // Passengers - profiles created WITHOUT user accounts (AppUser)
            // This satisfies the requirement that list endpoints must return items, 
            // while complying with "passengers must NOT be pre-created" (for OAuth2).
            val p1 = Passenger(
                id = UUID.fromString("10000000-0000-0000-0000-000000000001"),
                name = "Passenger One",
                email = "passenger1@example.com",
                user = null
            )
            p1.documents.add(TravelDocument(passenger = p1, documentNumber = "P123456", type = "PASSPORT", issuingCountry = "PT"))
            passengerRepository.save(p1)

            val p2 = Passenger(
                id = UUID.fromString("10000000-0000-0000-0000-000000000002"),
                name = "Passenger Two",
                email = "passenger2@example.com",
                user = null
            )
            p2.documents.add(TravelDocument(passenger = p2, documentNumber = "P654321", type = "PASSPORT", issuingCountry = "PT"))
            passengerRepository.save(p2)

            val p3 = Passenger(
                id = UUID.fromString("10000000-0000-0000-0000-000000000003"),
                name = "Passenger Three",
                email = "passenger3@example.com",
                user = null
            )
            p3.documents.add(TravelDocument(passenger = p3, documentNumber = "P777777", type = "PASSPORT", issuingCountry = "PT"))
            passengerRepository.save(p3)
        }
    }
}
