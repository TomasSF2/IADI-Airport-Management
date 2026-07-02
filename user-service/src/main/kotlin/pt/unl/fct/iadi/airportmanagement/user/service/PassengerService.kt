package pt.unl.fct.iadi.airportmanagement.user.service

import org.springframework.stereotype.Service
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.PassengerDTO
import pt.unl.fct.iadi.airportmanagement.user.controller.dto.toDTO
import pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository
import java.util.UUID

@Service
class PassengerService(
    private val passengerRepository: PassengerRepository,
    private val userRepository: UserRepository
) {
    fun getPassengerById(id: UUID): PassengerDTO {
        return passengerRepository.findById(id)
            .orElseThrow { NoSuchElementException("Passenger not found") }
            .toDTO()
    }

    fun searchPassengers(email: String?, name: String?, username: String? = null): List<PassengerDTO> {
        if (!username.isNullOrBlank()) {
            val passenger = passengerRepository.findByUserUsername(username).orElse(null)
            return if (passenger != null) listOf(passenger.toDTO()) else emptyList()
        }

        val normalizedName = if (name.isNullOrBlank()) null else name
        val normalizedEmail = if (email.isNullOrBlank()) null else email

        return passengerRepository
            .searchPassengers(normalizedName, normalizedEmail)
            .map { it.toDTO() }
    }

    fun getAllPassengers(): List<PassengerDTO> =
        passengerRepository.findAll().map { it.toDTO() }
}
