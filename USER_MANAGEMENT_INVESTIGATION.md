# User Management and Authentication Investigation

## 1. Current State Analysis

Based on the codebase analysis, the current implementation of user management is fragmented and somewhat misplaced:

*   **`flight-service`**: Currently acts as a de facto authentication provider. It contains:
    *   `UserRepository` and `User` entity.
    *   `UserDetailsServiceImpl` for Spring Security.
    *   `AuthController` which issues JWT tokens.
    *   Logic for both **Airline Representatives** and **Passengers**.
*   **`airline-service`**: Has its own security configuration but relies on JWT tokens issued elsewhere. It doesn't store users but validates tokens.
*   **`passenger-service`**: Currently empty. According to `ARCHITECTURE.md`, it should manage passenger profiles, but it doesn't currently handle authentication or user credentials.
*   **`api-gateway`**: Implements a simple `X-Api-Key` filter, which is more for service-to-service or external-to-internal basic protection rather than user-level authentication.
*   **Security Mechanism**: Most services use a custom `JwtFilter` and `JwtService` to validate tokens.

## 2. User Roles and Responsibility Mapping

To resolve the confusion, we should map each user type to the service that best represents its domain, or centralize them.

| User Role | Primary Domain Service | Responsibilities |
| :--- | :--- | :--- |
| **Passenger** | `passenger-service` | Profiles, documents, OAuth identity linkage. |
| **Airline Representative** | `airline-service` | Managing fleet and flights for a specific airline. |
| **Check-in Agent** | `airport-staff` (or `passenger-service`) | Assisting passengers, managing bookings. |
| **Airport Administrator** | `airport-staff` (or `flight-service`) | Global operational status management. |

## 3. The Authentication Challenge: Staff vs. Passengers

### Staff (Airline Reps, Agents, Admins)
*   **Nature**: Corporate users belonging to the organization or partner airlines.
*   **Auth Method**: Standard Username/Password (Login Form) is appropriate.
*   **Storage**: Database-backed.

### Passengers
*   **Nature**: Public users.
*   **Auth Method**: OAuth2 (GitHub, Google, etc.) is highly recommended for ease of use.
*   **Linkage**: An internal "Passenger" record must be linked to the OAuth unique ID (e.g., GitHub username or email).

## 4. Proposed Approaches

### Option A: Distributed User Management (Current direction)
Keep users in their respective services (Staff in `airline-service`, Passengers in `passenger-service`).
*   **Pros**: Follows strict microservice boundaries.
*   **Cons**: Extremely complex to manage global authentication. Every service needs to know how to validate different types of tokens or talk to different auth providers. Leads to duplicated security logic.

### Option B: Centralized IAM (Identity and Access Management) Service (Recommended)
Create (or repurpose) a service to handle all Identity concerns.
*   **Approach**: Create a new `iam-service` or use `passenger-service` as the "Identity Hub".
*   **Responsibilities**:
    *   Store all `User` credentials and roles.
    *   Handle Login (Username/Password) for Staff.
    *   Handle OAuth2 flows for Passengers.
    *   Issue a unified JWT that contains the `sub` (username), `roles`, and optional `airline_iata_code`.
*   **Pros**: 
    *   DRY (Don't Repeat Yourself) security logic.
    *   Single point of failure for security is easier to audit and harden.
    *   Clean separation between "Identity" (who you are) and "Profile" (details about you).

## 5. Conclusion and Best Path Forward

The best approach for this project is to **Centralize Authentication**. 

### Recommended Action Plan:
1.  **Extract Identity from `flight-service`**: Move the `UserRepository`, `User` model, and `AuthController` to a dedicated place.
2.  **Repurpose `passenger-service` as the Identity Provider**:
    *   It will hold both the "Identity" (credentials/OAuth IDs) and the "Profile" (name, documents).
    *   For Staff, it stores username/hash.
    *   For Passengers, it stores the OAuth linkage.
3.  **Refine JWT**: The JWT issued by this service should be the "source of truth" for all other services. Other services just need to validate the JWT signature and check the roles/claims.
4.  **Uniform Security Filters**: Create a shared library or consistent pattern for `JwtFilter` across all services so they can easily consume the unified token.

This approach eliminates the "great confusion" by having one service responsible for *who* the user is, while the other services focus on *what* that user can do within their specific domain.
