# Airport Management System

Final grade: 17.6

## Team Members and Contributions
- Alexandre Peres - 70004
- Tomás Ferreira - 73079

## Run and Test Instructions
### Run
#### Prerequisites
- Java 17 or higher
- Docker
- Docker & Docker Compose

#### 1. Production Mode (Integrated)
The easiest way to run the entire system, including the integrated React client, is using Docker Compose.
1. **Build and start all services**
   
    `docker-compose up -d`
    *Note: The React client is automatically built and bundled inside the `frontend-service` during the Maven build process.*

2. **Access the application**
    * Web Application (Integrated): http://localhost:8090
    * API Gateway: http://localhost:8080
    * Eureka Discovery Dashboard: http://localhost:8761

3. **API Documentation (Swagger UI)**:
    Each service exposes its own OpenAPI documentation. You can access them directly:
    * User Service: http://localhost:8081/swagger-ui.html
    * Booking Service: http://localhost:8082/swagger-ui.html
    * ...and so on for ports 8083–8086.

#### 2. Development Mode (Fast Iteration)
For active development, it is recommended to run the Backend and Frontend separately.

**Backend Services:**
Run the services through IntelliJ IDEA or via Maven:
`mvn spring-boot:run -pl [service-name] "-Dspring-boot.run.profiles=local"`

**React Frontend:**
1. Navigate to the `react-client` directory.
2. Install dependencies (first time only): `npm install`
3. Start the development server: `npm run dev`
4. Access the development frontend: http://localhost:5173 (Vite default port).

### Test
The project includes unit and integration tests for all modules.
1. **Backend Tests**
   Run all tests and generate coverage reports:
   
    `mvn clean test`

2. **Frontend Quality (Linting)**
    `cd react-client && npm run lint`

3. **Check Test Coverage**:
   JaCoCo is used for coverage reporting. After running the tests, you can find the HTML reports in:
   `[service-name]/target/site/jacoco/index.html`
   
    Example: `user-service/target/site/jacoco/index.html`

*Manual API Test*

An `api.http` file is provided in the root directory.
- Open this file in IntelliJ IDEA
- Ensure the system is running
- Click the 'Run' button next to the requests to test endpoints through the API Gateway
- Note: Ensure the X-Api-Key and Authorization headers are correctly set as per the examples in the file.

## Pre-created users 

| Username     | Password | Role                   |
|:-------------|:--------:|:-----------------------|
| admin        | password | Airport Admin          |
| agent1       | password | CheckIn Agent          |
| agent2       | password | CheckIn Agent          |
| airline_rep1 | password | Airline Representative |
| airline_rep2 | password | Airline Representative |
| baggage_hdl  | password | Baggage Handler        |


## Videos

- Video demonstrating React client: https://www.youtube.com/watch?v=O3VHmqbzKhQ
- Video showing interactioon with api.http file: https://www.youtube.com/watch?v=3yV_YyBhsHE
- Video showing interaction with the platform: https://www.youtube.com/watch?v=91egjZIv_1U

## Self-assessment table - Part 3

| Topic                                                               | Fulfillment (%) | Self-Assessment / Notes                                                                                                                                           |
|:--------------------------------------------------------------------|:---------------:|:------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Component Design & Reusability                                      |       90%       | Abstracted the most of the possible components, we could possibly had organized them even better and made it more modular but for the project we think it's good. |
| State Management (appropriate use of local state, context)          |       95%       | Used primarily local state, we could have explored more other options like using context and maybe using reducer.                                                 |
| API Integration & Error Handling                                    |       90%       | API Integration with the backend working as intended, maybe we could made some better error handling in some cases.                                               |
| React/TypeScript Best Practices                                     |      100%       | Correct usages of all the best known practices for React and TypeScript, including declaring types and maintain a React folder structure as usually suggested.    |
| Passenger Authentication & Session Management                       |      100%       | Implemented local credentials and multi-provider OAuth2 (Google/GitHub). Sessions are managed via JWT in `sessionStorage` for security.                           |
| Staff Authentication & Session Management                           |      100%       | RBAC fully implemented for Admins and Baggage Handlers. Redirection logic ensures staff land on their specialized dashboards immediately after login.             |
| Passenger User Experience                                           |      100%       | Responsive interface allowing passengers to view personal data, track live journeys, and manage baggage lifecycle with real-time updates.                         |
| Airport Administrator User Experience                               |      100%       | "Operational Center" with independent card refreshing and live status management for all system-wide flights.                                                     |
| Creativity Component (complexity and usefulness of additional card) |       90%       | End-to-end Baggage Self-Registration and Lifecycle system. Syncs Booking, Journey, and Baggage services to allow user-initiated tag registration.                 |
| Documentation (REACT_CLIENT.md completeness and accuracy)           |      100%       | Detailed documentation of the component hierarchy, technical justifications (state/auth/routing), and creativity component workflow.                              |
| Production Build & Maven Integration                                |      100%       | Fully automated Vite build and bundling into the Spring Boot JAR via `frontend-maven-plugin` and `maven-resources-plugin`.                                        |
| Demonstration Video                                                 |      100%       | Video created showing all React client features and the integration with the backend and SSR application.                                                         |




## Self-assessment table - Part 2

| Topic                                                                       | Fulfillment (%) | Self-Assessment / Notes                                                                                                                                                                                                               |
|:----------------------------------------------------------------------------|:---------------:|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Architecture Consistency with Part 1                                        |       75%       | Maintained core service boundaries; evolved Passenger Service to User Service to centralize security, and did some changes <br/> in the DB schemas.                                                                                   |
| Microservices Design Quality                                                |      100%       | Full database-per-service isolation and Feign-based inter-service communication.                                                                                                                                                      |
| API Design & RESTfulness (OpenAPI)                                          |      100%       | Clean RESTful endpoints documented with Swagger/OpenAPI across all services.                                                                                                                                                          |
| API Gateway & Service Discovery                                             |      100%       | Eureka discovery and Gateway routing with global API Key validation working correctly.                                                                                                                                                |
| Authentication Implementation                                               |      100%       | Secure JWT-based auth with shared secret and multi-provider OAuth2 (GitHub/Google) for passengers                                                                                                                                     |
| Authorization (RBAC & MBAC)                                                 |      100%       | Robust RBAC via roles and MBAC via custom security expressions to protect data privacy.                                                                                                                                               |
| Web Application Quality (SSR, usability, correct interaction with services) |       75%       | Responsive SSR app using Thymeleaf and HTMX for a modern feel without custom JS.                                                                                                                                                      |
| User Stories Coverage (completeness/correctness)                            |      100%       | All 12 mandatory user stories implemented, including complex booking and journey tracking.                                                                                                                                            |
| Data Modeling & Persistence                                                 |      100%       | Clean MySQL schema per service with Virtual Foreign Keys to maintain service autonomy.                                                                                                                                                |
| Testing Quality (unit and integration tests)                                |       90%       | Comprehensive test suite for services and security; coverage verified with JaCoCo and in IntelliJ, more tests could be added.                                                                                                         |
| Logging & Observability                                                     |       85%       | Centralized logging via interceptors and standardized error handling across all microservices, it could be improved.                                                                                                                  |
| Code Quality & Organization                                                 |       95%       | Idiomatic Kotlin code, consistent DTO patterns, and clear multi-module Maven structure, but there's also room for improvement.                                                                                                        |
| Complexity of Additional User Stories                                       |       85%       | Medium-high complexity. Both user stories involve interactions between multiple microservices and require Feign-based communication to validate data, enforce business rules, and keep the baggage and journey workflows consistent.  |
| DevOps & Setup (docker-compose, ease of use)                                |       90%       | Single-command setup for the entire database environment via Docker Compose, would have to be a bit more tested, to make sure everything is working before saying 100%                                                                |
| Demonstration videos                                                        |       75%       | Did not show the interaction with the app with the extra user stories                                                                                                                                                                 |

## Conclusions
This project provided a comprehensive, hands-on experience in building a distributed system from the ground up. 
The primary learning outcome was mastering the microservices architecture, specifically understanding how to maintain service autonomy using the **database-per-service** pattern. 
We gained deep knowledge in securing inter-service communication with **JWT**, implementing complex **OAuth2** flows for external authentication, and using **Service Discovery (Eureka)** 
and an **API Gateway** to manage a multi-module ecosystem. Additionally, we learned to leverage **HTMX** to create
dynamic, responsive web interfaces without abandoning the simplicity of Server-Side Rendering (SSR).

The most significant challenge was the high complexity of the project relative to the tight deadline, even after postponing it. 
Coordinating multiple microservices, ensuring data consistency via virtual foreign keys, and implementing robust security rules (RBAC/MBAC) required more synchronization than initially
expected. 
We encountered specific difficulties in debugging inter-service Feign calls and configuring the security filters to handle 
both local and OAuth2 users simultaneously. Due to the time constraints, some of the more advanced UI features and exhaustive edge-case handling we originally planned
had to be scoped down to focus on fulfilling the core requirements and ensuring system stability

The time invested in this project was significant, significantly exceeding the typical workload 
of other university projects. 
A large portion of this time was dedicated to debugging problems regarding security and ensuring that the testing suite met the 50% coverage threshold across all
modules, which proved to be a time-consuming but necessary task for a system of this scale.

Positive Aspects
- **Technical Integration**: Successfully integrating diverse technologies 
    (Spring Boot, MySQL, GitHub OAuth2, HTMX) into a single, cohesive system was highly rewarding.
- **Architectural Scalability**: The final system feels truly scalable; 
    adding a new service or scaling an existing one is straightforward due to the modular design.
- **Modern Tech Stack**: Working with Kotlin and Spring Boot 3.5 
    provided us with modern industry tools that are highly relevant for our future careers.

Not So Positive Aspects
- **Scope for the time of the project**: The breadth of the requirements (from backend logic to frontend SSR and security) felt slightly overwhelming for a single project phase, 
    leading to several late-night sessions to ensure everything was somewhat ready.
- **Debugging Complexity**: Debugging issues that span multiple services (like the "PATCH" method support in Feign)
  is inherently harder than in a monolith, as it requires tracing requests through the Gateway and into specific service logs.
