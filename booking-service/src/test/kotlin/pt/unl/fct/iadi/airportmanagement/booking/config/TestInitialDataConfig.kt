package pt.unl.fct.iadi.airportmanagement.booking.config

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.booking.model.Booking
import pt.unl.fct.iadi.airportmanagement.booking.repository.BookingRepository

class TestInitialDataConfig {

    @Test
    fun `initBookings should save data when repository is empty`() {
        val repository: BookingRepository = mock()
        whenever(repository.count()).thenReturn(0L)

        val config = InitialDataConfig()
        val runner = config.initBookings(repository)
        runner.run()

        verify(repository).saveAll(any<List<Booking>>())
    }

    @Test
    fun `initBookings should not save data when repository is not empty`() {
        val repository: BookingRepository = mock()
        whenever(repository.count()).thenReturn(10L)

        val config = InitialDataConfig()
        val runner = config.initBookings(repository)
        runner.run()

        verify(repository, never()).saveAll(any<List<Booking>>())
    }
}
