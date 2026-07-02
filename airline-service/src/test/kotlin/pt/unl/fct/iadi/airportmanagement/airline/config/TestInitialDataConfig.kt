package pt.unl.fct.iadi.airportmanagement.airline.config

import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.argThat
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import pt.unl.fct.iadi.airportmanagement.airline.model.AircraftType
import pt.unl.fct.iadi.airportmanagement.airline.model.Airline
import pt.unl.fct.iadi.airportmanagement.airline.repository.AircraftTypeRepository
import pt.unl.fct.iadi.airportmanagement.airline.repository.AirlineRepository

class TestInitialDataConfig {

    private val airlineRepository: AirlineRepository = mock()
    private val aircraftTypeRepository: AircraftTypeRepository = mock()
    private val config = InitialDataConfig()

    @Test
    fun `initDatabase should seed data when database is empty`() {
        whenever(airlineRepository.count())
            .thenReturn(0L)

        val runner = config
            .initDatabase(airlineRepository, aircraftTypeRepository)
        runner.run()

        // verify airlines were saved
        verify(airlineRepository).saveAll(argThat<List<Airline>> { airlines ->
            airlines.size == 3 && airlines.any { it.iataCode == "TP" }
        })

        // verify types were saved
        verify(aircraftTypeRepository).saveAll(argThat<List<AircraftType>> { types ->
            types.size == 5 && types.any { it.modelName == "Airbus A320" }
        })
    }

    @Test
    fun `initDatabase should not seed data when database is already populated`() {
        whenever(airlineRepository.count())
            .thenReturn(10L)

        val runner = config
            .initDatabase(airlineRepository, aircraftTypeRepository)
        runner.run()

        // ensure saveAll was not called
        verify(airlineRepository, never())
            .saveAll(any<List<Airline>>())
        verify(aircraftTypeRepository, never())
            .saveAll(any<List<AircraftType>>())
    }
}