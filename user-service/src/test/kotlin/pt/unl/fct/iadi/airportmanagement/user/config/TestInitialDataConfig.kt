package pt.unl.fct.iadi.airportmanagement.user.config

import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.security.crypto.password.PasswordEncoder
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser
import pt.unl.fct.iadi.airportmanagement.user.model.Passenger
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository

import pt.unl.fct.iadi.airportmanagement.user.repository.PassengerRepository

class TestInitialDataConfig {

    @Test
    fun `initUsers should save data when repository is empty`() {
        val userRepository: UserRepository = mock()
        val passengerRepository: PassengerRepository = mock()
        val passwordEncoder: PasswordEncoder = mock()

        whenever(userRepository.count()).thenReturn(0L)
        whenever(passwordEncoder.encode(any())).thenReturn("hashed_password")
        whenever(userRepository.save(any<AppUser>())).thenAnswer { it.arguments[0] }
        whenever(passengerRepository.save(any<Passenger>())).thenAnswer { it.arguments[0] }

        val config = InitialDataConfig()
        val runner = config.initUsers(userRepository, passengerRepository, passwordEncoder)
        runner.run()

        // Since I'm using .save() instead of .saveAll() in the new implementation
        verify(userRepository, atLeastOnce()).save(any())
        verify(passengerRepository, atLeastOnce()).save(any())
    }

    @Test
    fun `initUsers should not save data when repository is not empty`() {
        val userRepository: UserRepository = mock()
        val passengerRepository: PassengerRepository = mock()
        val passwordEncoder: PasswordEncoder = mock()

        whenever(userRepository.count()).thenReturn(10L)

        val config = InitialDataConfig()
        val runner = config.initUsers(userRepository, passengerRepository, passwordEncoder)
        runner.run()

        verify(userRepository, never()).save(any())
        verify(passengerRepository, never()).save(any())
    }
}
