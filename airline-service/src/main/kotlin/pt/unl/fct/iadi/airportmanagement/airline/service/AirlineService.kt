package pt.unl.fct.iadi.airportmanagement.airline.service

import org.springframework.stereotype.Service
import pt.unl.fct.iadi.airportmanagement.airline.controller.dto.AircraftTypeDTO
import pt.unl.fct.iadi.airportmanagement.airline.controller.dto.toDTO
import pt.unl.fct.iadi.airportmanagement.airline.repository.AircraftTypeRepository
import java.util.UUID

@Service
class AirlineService(
    private val aircraftTypeRepository: AircraftTypeRepository
){

    fun verifyAircraftType(iata: String, id: UUID): Boolean {
        return aircraftTypeRepository.findByIdAndAirlineIataCode(id, iata) != null
    }

    fun getAllAircraftTypes(iata: String): List<AircraftTypeDTO> {
        val aircraftTypes = aircraftTypeRepository.findAllByAirlineIataCode(iata)
        return aircraftTypes.map { it.toDTO() }
    }
}