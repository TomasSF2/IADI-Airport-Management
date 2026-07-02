package pt.unl.fct.iadi.airportmanagement.user.security

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser
import pt.unl.fct.iadi.airportmanagement.user.model.UserRole
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository
import java.util.*
import org.springframework.security.core.userdetails.UsernameNotFoundException

class TestUserDetailsService {

    private val repository: UserRepository = mock()
    private val service = UserDetailsServiceImpl(repository)

    @Test
    fun `loadUserByUsername should return user when exists`() {
        val user = AppUser("user", "hash", UserRole.ROLE_AIRPORT_ADMIN)
        whenever(repository.findById("user")).thenReturn(Optional.of(user))

        val result = service.loadUserByUsername("user")

        assertNotNull(result)
        assertEquals("user", result.username)
        assertEquals("hash", result.password)
        assertTrue(result.authorities.any { it.authority == "ROLE_AIRPORT_ADMIN" })
    }

    @Test
    fun `loadUserByUsername should throw exception when not found`() {
        whenever(repository.findById("none"))
            .thenReturn(Optional.empty())

        assertThrows<UsernameNotFoundException> {
            service.loadUserByUsername("none")
        }
    }
}
