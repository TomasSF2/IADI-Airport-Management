package pt.unl.fct.iadi.airportmanagement.journey.config

import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.TransactionStatus
import pt.unl.fct.iadi.airportmanagement.journey.model.Journey
import pt.unl.fct.iadi.airportmanagement.journey.repository.JourneyRepository

class TestInitialDataConfig {

    @Test
    fun `initJourneys should persist data when repository is empty`() {
        val journeyRepository = mock<JourneyRepository>()
        val entityManager = mock<EntityManager>()
        val transactionManager = mock<PlatformTransactionManager>()
        val transactionStatus = mock<TransactionStatus>()

        whenever(journeyRepository.count()).thenReturn(0L)
        whenever(transactionManager.getTransaction(any())).thenReturn(transactionStatus)

        val config = InitialDataConfig()
        val runner = config.initJourneys(journeyRepository, entityManager, transactionManager)
        runner.run()

        verify(entityManager, atLeastOnce()).persist(any<Journey>())
        verify(transactionManager).getTransaction(any())
    }

    @Test
    fun `initJourneys should not persist data when repository already has data`() {
        val journeyRepository = mock<JourneyRepository>()
        val entityManager = mock<EntityManager>()
        val transactionManager = mock<PlatformTransactionManager>()

        whenever(journeyRepository.count()).thenReturn(16L)

        val config = InitialDataConfig()
        val runner = config.initJourneys(journeyRepository, entityManager, transactionManager)
        runner.run()

        verify(entityManager, never()).persist(any<Journey>())
        verify(transactionManager, never()).getTransaction(any())
    }
}
