package pt.unl.fct.iadi.airportmanagement.journey.config

import jakarta.persistence.EntityManager
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.support.TransactionTemplate
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyHistory
import pt.unl.fct.iadi.airportmanagement.journey.model.JourneyStatus
import pt.unl.fct.iadi.airportmanagement.journey.repository.JourneyRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Configuration
class InitialDataConfig {

    @Bean
    fun initJourneys(
        journeyRepository: JourneyRepository,
        entityManager: EntityManager,
        transactionManager: PlatformTransactionManager
    ) = CommandLineRunner {

        if (journeyRepository.count() == 0L) {
            val today = LocalDate.now()

            val flightTp101 = UUID.fromString("30000000-0000-0000-0000-000000000101")
            val flightTp102 = UUID.fromString("30000000-0000-0000-0000-000000000102")
            val flightAf202 = UUID.fromString("30000000-0000-0000-0000-000000000202")
            val flightTp901 = UUID.fromString("30000000-0000-0000-0000-000000000901")
            val flightTp902 = UUID.fromString("30000000-0000-0000-0000-000000000902")
            val flightTp903 = UUID.fromString("30000000-0000-0000-0000-000000000903")
            val flightAf901 = UUID.fromString("30000000-0000-0000-0000-000000000904")
            val flightTp904 = UUID.fromString("30000000-0000-0000-0000-000000000905")
            val flightLh901 = UUID.fromString("30000000-0000-0000-0000-000000000906")
            val flightTp999 = UUID.fromString("30000000-0000-0000-0000-000000000999")

            val passenger1Id = UUID.fromString("10000000-0000-0000-0000-000000000001")
            val passenger2Id = UUID.fromString("10000000-0000-0000-0000-000000000002")
            val passenger3Id = UUID.fromString("10000000-0000-0000-0000-000000000003")

            var historyCounter = 1

            fun h(status: JourneyStatus): HistorySeed {
                val seed = HistorySeed(
                    id = historyId(historyCounter),
                    status = status
                )
                historyCounter++
                return seed
            }

            fun completedHistory() = listOf(
                h(JourneyStatus.BOOKED),
                h(JourneyStatus.CHECKED_IN),
                h(JourneyStatus.BAGGAGE_DROPPED),
                h(JourneyStatus.IN_FLIGHT),
                h(JourneyStatus.COMPLETED),
                h(JourneyStatus.COMPLETED)
            )

            val journeys = listOf(
                createJourney(
                    id = journeyId(1),
                    bookingId = bookingId(1),
                    passengerId = passenger1Id,
                    flightId = flightTp101,
                    travelDate = today,
                    history = listOf(
                        h(JourneyStatus.BOOKED)
                    )
                ),

                createJourney(
                    id = journeyId(2),
                    bookingId = bookingId(1),
                    passengerId = passenger2Id,
                    flightId = flightTp101,
                    travelDate = today,
                    history = listOf(
                        h(JourneyStatus.BOOKED)
                    )
                ),

                createJourney(
                    id = journeyId(3),
                    bookingId = bookingId(2),
                    passengerId = passenger1Id,
                    flightId = flightTp102,
                    travelDate = today.plusDays(1),
                    history = listOf(
                        h(JourneyStatus.BOOKED)
                    )
                ),

                createJourney(
                    id = journeyId(4),
                    bookingId = bookingId(3),
                    passengerId = passenger2Id,
                    flightId = flightAf202,
                    travelDate = today,
                    history = listOf(
                        h(JourneyStatus.BOOKED),
                        h(JourneyStatus.CHECKED_IN)
                    )
                ),

                createJourney(
                    id = journeyId(5),
                    bookingId = bookingId(3),
                    passengerId = passenger3Id,
                    flightId = flightAf202,
                    travelDate = today,
                    history = listOf(
                        h(JourneyStatus.BOOKED),
                        h(JourneyStatus.CHECKED_IN)
                    )
                ),

                createJourney(
                    id = journeyId(6),
                    bookingId = bookingId(4),
                    passengerId = passenger3Id,
                    flightId = flightTp999,
                    travelDate = today,
                    history = listOf(
                        h(JourneyStatus.BOOKED),
                        h(JourneyStatus.CANCELLED)
                    )
                ),

                createJourney(
                    id = journeyId(7),
                    bookingId = bookingId(5),
                    passengerId = passenger1Id,
                    flightId = flightTp901,
                    travelDate = today.minusDays(45),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(8),
                    bookingId = bookingId(6),
                    passengerId = passenger2Id,
                    flightId = flightTp902,
                    travelDate = today.minusDays(30),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(9),
                    bookingId = bookingId(7),
                    passengerId = passenger3Id,
                    flightId = flightTp903,
                    travelDate = today.minusDays(20),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(10),
                    bookingId = bookingId(8),
                    passengerId = passenger1Id,
                    flightId = flightAf901,
                    travelDate = today.minusDays(10),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(11),
                    bookingId = bookingId(8),
                    passengerId = passenger3Id,
                    flightId = flightAf901,
                    travelDate = today.minusDays(10),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(12),
                    bookingId = bookingId(9),
                    passengerId = passenger1Id,
                    flightId = flightTp904,
                    travelDate = today.minusDays(5),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(13),
                    bookingId = bookingId(9),
                    passengerId = passenger2Id,
                    flightId = flightTp904,
                    travelDate = today.minusDays(5),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(14),
                    bookingId = bookingId(9),
                    passengerId = passenger3Id,
                    flightId = flightTp904,
                    travelDate = today.minusDays(5),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(15),
                    bookingId = bookingId(10),
                    passengerId = passenger2Id,
                    flightId = flightLh901,
                    travelDate = today.minusDays(60),
                    history = completedHistory()
                ),

                createJourney(
                    id = journeyId(16),
                    bookingId = bookingId(10),
                    passengerId = passenger3Id,
                    flightId = flightLh901,
                    travelDate = today.minusDays(60),
                    history = completedHistory()
                )
            )

            TransactionTemplate(transactionManager).executeWithoutResult {
                journeys.forEach { journey ->
                    entityManager.persist(journey)
                }
            }
        }
    }

    private fun createJourney(
        id: UUID,
        bookingId: UUID,
        passengerId: UUID,
        flightId: UUID,
        travelDate: LocalDate,
        history: List<HistorySeed>
    ): Journey {
        val journey = Journey(
            id = id,
            bookingId = bookingId,
            passengerId = passengerId,
            flightId = flightId,
            travelDate = travelDate,
            status = history.last().status,
            createdAt = LocalDateTime.now()
        )

        journey.history.addAll(
            history.map { historySeed ->
                JourneyHistory(
                    id = historySeed.id,
                    journey = journey,
                    stateReached = historySeed.status
                )
            }
        )

        return journey
    }

    private fun journeyId(number: Int): UUID =
        UUID.fromString("a0000000-0000-0000-0000-${number.toString().padStart(12, '0')}")

    private fun historyId(number: Int): UUID =
        UUID.fromString("b0000000-0000-0000-0000-${number.toString().padStart(12, '0')}")

    private fun bookingId(number: Int): UUID =
        UUID.fromString("50000000-0000-0000-0000-${number.toString().padStart(12, '0')}")

    private data class HistorySeed(
        val id: UUID,
        val status: JourneyStatus
    )
}