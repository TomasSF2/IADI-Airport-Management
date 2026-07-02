package pt.unl.fct.iadi.airportmanagement.user.security

import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import pt.unl.fct.iadi.airportmanagement.user.repository.UserRepository

@Service
class UserDetailsServiceImpl(
    private val userRepository: UserRepository) : UserDetailsService
{

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userRepository.findById(username)
            .orElseThrow { UsernameNotFoundException("User not found: $username") }

        return User.builder()
            .username(user.username)
            .password(user.passwordHash)
            .authorities(SimpleGrantedAuthority(user.role.name))
            .build()
    }
}
