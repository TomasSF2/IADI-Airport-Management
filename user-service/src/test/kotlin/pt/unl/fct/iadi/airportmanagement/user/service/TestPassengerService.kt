package pt.unl.fct.iadi.airportmanagement.user.service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository
import java.util.*

class TestPassengerService {

    private val repository: PassengerRepository = mock()
    private val userRepository: pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository = mock()
    private val service = PassengerService(repository, userRepository)

    @Test
    fun `getPassengerById should return DTO when found`() {
        val id = UUID.randomUUID()
        val passenger = Passenger(id, "Test", "test@example.com")
        whenever(repository.findById(id)).thenReturn(Optional.of(passenger))

        val result = service.getPassengerById(id)

        assertNotNull(result)
        assertEquals(id, result.id)
        assertEquals("Test", result.name)
    }

    @Test
    fun `getPassengerById should throw error when not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        assertThrows<NoSuchElementException> {
            service.getPassengerById(id)
        }
    }

    @Test
    fun `searchPassengers should return list`() {
        val passenger = Passenger(UUID.randomUUID(), "Test", "test@example.com")
        whenever(repository.searchPassengers(anyOrNull(), anyOrNull())).thenReturn(listOf(passenger))

        val result = service.searchPassengers("test@example.com", "Test")

        assertEquals(1, result.size)
        assertEquals("test@example.com", result[0].email)
    }

    @Test
    fun `searchPassengers with username should return list`() {
        val id = UUID.randomUUID()
        val passenger = Passenger(id, "Test", "test@example.com")
        whenever(repository.findByUserUsername("user")).thenReturn(Optional.of(passenger))

        val result = service.searchPassengers(null, null, "user")

        assertEquals(1, result.size)
        assertEquals(id, result[0].id)
    }

    @Test
    fun `getAllPassengers should return list`() {
        whenever(repository.findAll()).thenReturn(listOf(Passenger(UUID.randomUUID(), "Test", "test@example.com")))

        val result = service.getAllPassengers()

        assertEquals(1, result.size)
    }
}
