package pt.unl.fct.iadi.airportmanagement.flight.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.unl.fct.iadi.airportmanagement.flight.model.Airport
import pt.unl.fct.iadi.airportmanagement.flight.model.Amenity
import pt.unl.fct.iadi.airportmanagement.flight.model.Flight
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightSchedule
import pt.unl.fct.iadi.airportmanagement.flight.model.FlightStatus
import pt.unl.fct.iadi.airportmanagement.flight.model.IntermediateStop
import pt.unl.fct.iadi.airportmanagement.flight.repository.AirportRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.AmenityRepository
import pt.unl.fct.iadi.airportmanagement.flight.repository.FlightRepository
import java.time.DayOfWeek
import java.time.LocalTime
import java.util.UUID

@Configuration
class InitialDataConfig(
    private val flightRepository: FlightRepository,
    private val airportRepository: AirportRepository,
    private val amenityRepository: AmenityRepository
) {
    private val wifiId = UUID.fromString("40000000-0000-0000-0000-000000000001")
    private val mealsId = UUID.fromString("40000000-0000-0000-0000-000000000002")
    private val extraLegroomId = UUID.fromString("40000000-0000-0000-0000-000000000003")
    private val entertainmentId = UUID.fromString("40000000-0000-0000-0000-000000000004")

    @Bean
    fun initDatabase() = CommandLineRunner {
        initAirports()
        initAmenities()
        initFlights()
    }

    private fun initAirports() {
        if (airportRepository.count() == 0L) {
            val airports = listOf(
                Airport("LIS", "Lisbon Airport", "Lisbon", "Portugal"),
                Airport("OPO", "Porto Airport", "Porto", "Portugal"),
                Airport("MAD", "Madrid Barajas", "Madrid", "Spain"),
                Airport("CDG", "Charles de Gaulle", "Paris", "France"),
                Airport("BCN", "Barcelona El Prat", "Barcelona", "Spain"),
                Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany")
            )

            airportRepository.saveAll(airports)
        }
    }

    private fun initAmenities() {
        if (amenityRepository.count() == 0L) {
            val amenities = listOf(
                Amenity(wifiId, "Wi-Fi", "High speed internet"),
                Amenity(mealsId, "Meals", "Complimentary meals"),
                Amenity(extraLegroomId, "Extra Legroom", "More space for your legs"),
                Amenity(entertainmentId, "Entertainment", "Movies, series and music available onboard")
            )

            amenityRepository.saveAll(amenities)
        }
    }

    private fun initFlights() {
        if (flightRepository.count() > 0L) return

        val lis = airportRepository.findById("LIS").get()
        val mad = airportRepository.findById("MAD").get()
        val cdg = airportRepository.findById("CDG").get()
        val bcn = airportRepository.findById("BCN").get()
        val fra = airportRepository.findById("FRA").get()

        val amenities = amenityRepository.findAll().toMutableList()

        val tapA320Id = UUID.fromString("20000000-0000-0000-0000-000000000001")
        val tapA330Id = UUID.fromString("20000000-0000-0000-0000-000000000002")
        val airFranceB777Id = UUID.fromString("20000000-0000-0000-0000-000000000003")
        val airFranceA350Id = UUID.fromString("20000000-0000-0000-0000-000000000004")
        val lufthansaB747Id = UUID.fromString("20000000-0000-0000-0000-000000000005")

        val tp101 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000101"),
            flightNumber = "TP101",
            airlineIataCode = "TP",
            aircraftTypeId = tapA320Id,
            departureAirport = lis,
            arrivalAirport = mad,
            status = FlightStatus.SCHEDULED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000101"),
                plannedDeparture = LocalTime.of(8, 30),
                plannedArrival = LocalTime.of(10, 0),
                daysOfOperations = mutableSetOf(
                    DayOfWeek.SUNDAY,
                    DayOfWeek.MONDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.FRIDAY
                )
            ),
            amenities = amenities.take(2).toMutableList()
        )

        val tp102 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000102"),
            flightNumber = "TP102",
            airlineIataCode = "TP",
            aircraftTypeId = tapA320Id,
            departureAirport = lis,
            arrivalAirport = bcn,
            status = FlightStatus.SCHEDULED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000102"),
                plannedDeparture = LocalTime.of(9, 45),
                plannedArrival = LocalTime.of(12, 30),
                daysOfOperations = mutableSetOf(
                    DayOfWeek.SUNDAY,
                    DayOfWeek.TUESDAY,
                    DayOfWeek.THURSDAY
                )
            ),
            amenities = amenities.take(3).toMutableList()
        )

        tp102.intermediateStops.add(
            IntermediateStop(
                id = UUID.fromString("80000000-0000-0000-0000-000000000001"),
                flight = tp102,
                stopOrder = 1,
                airport = mad
            )
        )

        val af202 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000202"),
            flightNumber = "AF202",
            airlineIataCode = "AF",
            aircraftTypeId = airFranceB777Id,
            departureAirport = cdg,
            arrivalAirport = lis,
            status = FlightStatus.BOARDING,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000202"),
                plannedDeparture = LocalTime.of(14, 0),
                plannedArrival = LocalTime.of(15, 40),
                daysOfOperations = mutableSetOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.THURSDAY,
                    DayOfWeek.SATURDAY
                )
            ),
            amenities = amenities.take(3).toMutableList()
        )

        val tp901 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000901"),
            flightNumber = "TP901",
            airlineIataCode = "TP",
            aircraftTypeId = tapA320Id,
            departureAirport = lis,
            arrivalAirport = mad,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000901"),
                plannedDeparture = LocalTime.of(7, 15),
                plannedArrival = LocalTime.of(8, 45),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(2).toMutableList()
        )

        val tp902 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000902"),
            flightNumber = "TP902",
            airlineIataCode = "TP",
            aircraftTypeId = tapA330Id,
            departureAirport = mad,
            arrivalAirport = lis,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000902"),
                plannedDeparture = LocalTime.of(11, 0),
                plannedArrival = LocalTime.of(12, 25),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(2).toMutableList()
        )

        val tp903 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000903"),
            flightNumber = "TP903",
            airlineIataCode = "TP",
            aircraftTypeId = tapA320Id,
            departureAirport = lis,
            arrivalAirport = bcn,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000903"),
                plannedDeparture = LocalTime.of(16, 20),
                plannedArrival = LocalTime.of(18, 55),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(3).toMutableList()
        )

        val af901 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000904"),
            flightNumber = "AF901",
            airlineIataCode = "AF",
            aircraftTypeId = airFranceA350Id,
            departureAirport = cdg,
            arrivalAirport = lis,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000904"),
                plannedDeparture = LocalTime.of(13, 30),
                plannedArrival = LocalTime.of(15, 10),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(3).toMutableList()
        )

        val tp904 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000905"),
            flightNumber = "TP904",
            airlineIataCode = "TP",
            aircraftTypeId = tapA330Id,
            departureAirport = lis,
            arrivalAirport = cdg,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000905"),
                plannedDeparture = LocalTime.of(10, 0),
                plannedArrival = LocalTime.of(12, 0),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(2).toMutableList()
        )

        val lh901 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000906"),
            flightNumber = "LH901",
            airlineIataCode = "LH",
            aircraftTypeId = lufthansaB747Id,
            departureAirport = fra,
            arrivalAirport = lis,
            status = FlightStatus.ARRIVED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000906"),
                plannedDeparture = LocalTime.of(8, 10),
                plannedArrival = LocalTime.of(10, 20),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(3).toMutableList()
        )

        val tp999 = Flight(
            id = UUID.fromString("30000000-0000-0000-0000-000000000999"),
            flightNumber = "TP999",
            airlineIataCode = "TP",
            aircraftTypeId = tapA320Id,
            departureAirport = lis,
            arrivalAirport = mad,
            status = FlightStatus.CANCELLED,
            schedule = FlightSchedule(
                id = UUID.fromString("70000000-0000-0000-0000-000000000999"),
                plannedDeparture = LocalTime.of(18, 0),
                plannedArrival = LocalTime.of(19, 30),
                daysOfOperations = DayOfWeek.entries.toMutableSet()
            ),
            amenities = amenities.take(2).toMutableList()
        )

        val shuttleFlights = generateHighFreqRoute(
            origin = lis,
            destination = cdg,
            aircraftTypeId = tapA320Id,
            amenities = amenities.take(2).toMutableList()
        )

        flightRepository.saveAll(
            listOf(
                tp101,
                tp102,
                af202,
                tp901,
                tp902,
                tp903,
                af901,
                tp904,
                lh901,
                tp999
            ) + shuttleFlights
        )
    }

    /**
     * Generates a high-frequency route between 2 airports.
     */
    private fun generateHighFreqRoute(
        origin: Airport,
        destination: Airport,
        aircraftTypeId: UUID,
        amenities: List<Amenity>
    ): List<Flight> {
        val flights = mutableListOf<Flight>()
        var startTime = LocalTime.of(6, 0)

        for (i in 1..9) {
            val arrivalTime = startTime.plusHours(2)

            flights.add(
                Flight(
                    id = UUID.randomUUID(),
                    flightNumber = "TP${500 + i}",
                    airlineIataCode = "TP",
                    aircraftTypeId = aircraftTypeId,
                    departureAirport = origin,
                    arrivalAirport = destination,
                    status = FlightStatus.SCHEDULED,
                    schedule = FlightSchedule(
                        id = UUID.randomUUID(),
                        plannedDeparture = startTime,
                        plannedArrival = arrivalTime,
                        daysOfOperations = DayOfWeek.entries.toMutableSet()
                    ),
                    amenities = amenities.toMutableList()
                )
            )

            startTime = startTime.plusHours(1)
        }

        return flights
    }
}