package pt.unl.fct.iadi.airportmanagement.baggage.config

import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyIterable
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.baggage.repository.BaggageClaimRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.HandlingZoneRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.LostAndFoundReportRepository
import pt.unl.fct.iadi.airportmanagement.baggage.repository.TransitRecordRepository

class TestInitialDataConfig {

    private val baggageClaimRepository = mock<BaggageClaimRepository>()
    private val handlingZoneRepository = mock<HandlingZoneRepository>()
    private val transitRecordRepository = mock<TransitRecordRepository>()
    private val lostAndFoundReportRepository = mock<LostAndFoundReportRepository>()

    @Test
    fun `initBaggageData should save initial data when repositories are empty`() {
        whenever(handlingZoneRepository.count()).thenReturn(0L)
        whenever(baggageClaimRepository.count()).thenReturn(0L)
        whenever(handlingZoneRepository.findAll()).thenReturn(emptyList())

        val config = InitialDataConfig()
        val runner = config.initBaggageData(
            baggageClaimRepository,
            handlingZoneRepository,
            transitRecordRepository,
            lostAndFoundReportRepository
        )

        runner.run()

        verify(handlingZoneRepository).saveAll(anyIterable())
        verify(baggageClaimRepository).saveAll(anyIterable())
    }

    @Test
    fun `initBaggageData should not save data when repositories are not empty`() {
        whenever(handlingZoneRepository.count()).thenReturn(4L)
        whenever(baggageClaimRepository.count()).thenReturn(2L)

        val config = InitialDataConfig()
        val runner = config.initBaggageData(
            baggageClaimRepository,
            handlingZoneRepository,
            transitRecordRepository,
            lostAndFoundReportRepository
        )

        runner.run()

        verify(handlingZoneRepository, never()).saveAll(anyIterable())
        verify(baggageClaimRepository, never()).saveAll(anyIterable())
    }
}
