package pt.unl.fct.iadi.airportmanagement.baggage.config

import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import pt.unl.fct.iadi.airportmanagement.baggage.model.*
import pt.unl.fct.iadi.airportmanagement.baggage.repository.BaggageClaimRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.HandlingZoneRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.LostAndFoundReportRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.TransitRecordRepository
import java.time.LocalDateTime
import java.util.UUID

@Configuration
class InitialDataConfig {

    @Bean
    fun initBaggageData(
        baggageClaimRepository: BaggageClaimRepository,
        handlingZoneRepository: HandlingZoneRepository,
        transitRecordRepository: TransitRecordRepository,
        lostAndFoundReportRepository: LostAndFoundReportRepository
    ) = CommandLineRunner {

        if (handlingZoneRepository.count() == 0L) {
            handlingZoneRepository.saveAll(
                listOf(
                    HandlingZone(
                        id = zoneId(1),
                        terminal = "T1",
                        zoneType = "SCREENING_BELT"
                    ),
                    HandlingZone(
                        id = zoneId(2),
                        terminal = "T1",
                        zoneType = "SORTING_CAROUSEL"
                    ),
                    HandlingZone(
                        id = zoneId(3),
                        terminal = "T1",
                        zoneType = "LOADING_BAY"
                    ),
                    HandlingZone(
                        id = zoneId(4),
                        terminal = "T2",
                        zoneType = "SCREENING_BELT"
                    )
                )
            )
        }

        if (baggageClaimRepository.count() == 0L) {
            val passenger2Id = UUID.fromString("10000000-0000-0000-0000-000000000002")
            val passenger3Id = UUID.fromString("10000000-0000-0000-0000-000000000003")
            val booking3Id = UUID.fromString("50000000-0000-0000-0000-000000000003")
            val flightAf202 = UUID.fromString("30000000-0000-0000-0000-000000000202")

            val claim1 = BaggageClaim(
                id = claimId(1),
                passengerId = passenger2Id,
                bookingId = booking3Id,
                flightId = flightAf202,
                receiptIssued = true,
                createdAt = LocalDateTime.now().minusHours(5)
            )
            val item1 = BaggageItem(
                id = itemId(1),
                claim = claim1,
                tagNumber = "AF202-P2-001",
                status = ItemStatus.DROPPED
            )
            val item2 = BaggageItem(
                id = itemId(2),
                claim = claim1,
                tagNumber = "AF202-P2-002",
                status = ItemStatus.REGISTERED
            )
            claim1.items.addAll(listOf(item1, item2))

            val claim2 = BaggageClaim(
                id = claimId(2),
                passengerId = passenger3Id,
                bookingId = booking3Id,
                flightId = flightAf202,
                receiptIssued = false,
                createdAt = LocalDateTime.now().minusHours(4)
            )
            val item3 = BaggageItem(
                id = itemId(3),
                claim = claim2,
                tagNumber = "AF202-P3-001",
                status = ItemStatus.REGISTERED
            )
            claim2.items.add(item3)

            baggageClaimRepository.saveAll(listOf(claim1, claim2))

            val zones = handlingZoneRepository.findAll().associateBy { it.id }
            val screening = zones[zoneId(1)] ?: return@CommandLineRunner
            val sorting = zones[zoneId(2)] ?: return@CommandLineRunner

            transitRecordRepository.saveAll(
                listOf(
                    TransitRecord(
                        id = transitId(1),
                        baggageItem = item1,
                        handlingZone = screening,
                        transitTime = LocalDateTime.now().minusHours(4)
                    ),
                    TransitRecord(
                        id = transitId(2),
                        baggageItem = item1,
                        handlingZone = sorting,
                        transitTime = LocalDateTime.now().minusHours(3)
                    )
                )
            )

            lostAndFoundReportRepository.save(
                LostAndFoundReport(
                    id = reportId(1),
                    reportedByPassengerId = passenger2Id,
                    baggageItem = item2,
                    description = "Black cabin suitcase with a blue ribbon on the handle.",
                    status = LostItemStatus.MATCHED,
                    reportedAt = LocalDateTime.now().minusHours(2)
                )
            )
        }
    }

    private fun claimId(number: Int): UUID = UUID.fromString("60000000-0000-0000-0000-%012d".format(number))
    private fun itemId(number: Int): UUID = UUID.fromString("61000000-0000-0000-0000-%012d".format(number))
    private fun zoneId(number: Int): UUID = UUID.fromString("62000000-0000-0000-0000-%012d".format(number))
    private fun transitId(number: Int): UUID = UUID.fromString("63000000-0000-0000-0000-%012d".format(number))
    private fun reportId(number: Int): UUID = UUID.fromString("64000000-0000-0000-0000-%012d".format(number))
}