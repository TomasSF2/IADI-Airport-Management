package pt.unl.fct.iadi.airportmanagement.user.model

import jakarta.persistence.*


@Entity
@Table(name = "users")
class AppUser(
    @Id
    var username: String,

    @Column(nullable = false)
    var passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var role: UserRole,

    var airlineIataCode: String? = null,

    var oauthProvider: String? = null,
    var oauthProviderId: String? = null
)




