package pt.unl.fct.iadi.airportmanagement.user.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import pt.unl.fct.iadi.airportmanagement.user.model.AppUser

@Repository
interface UserRepository : JpaRepository<AppUser, String> {
    fun findByOauthProviderAndOauthProviderId(oauthProvider: String, oauthProviderId: String): AppUser?
}