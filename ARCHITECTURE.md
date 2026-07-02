# Airport Management System - Architecture Design

**Students:**
- Alexandre Peres - 70004 
- Tomás Ferreira - 73079

--- 
# Phase 2

## 1. Implemented Microservices
The system has been implemented as a multi-module Maven project consisting of the following microservices:

- **Eureka Server**: Provides service discovery and registration.
- **API Gateway**: Central entry point for all service requests. Handles routing, API Key validation (`X-Api-Key`), and acts as a security perimeter.
- **User Service**: Manages user accounts (`AppUser`) and passenger profiles. Handles authentication (local login and OAuth2) and issues JWT tokens.
- **Airline Service**: Maintains the catalog of airlines and their associated aircraft types.
- **Flight Service**: Responsible for flight creation, searching, scheduling, and operational status updates.
- **Booking Service**: Manages the lifecycle of flight bookings, including multi-passenger support and seat assignments (check-in)
- **Baggage Service**: Manages baggage claims and baggage items associated with passenger bookings, allowing checked-in passengers to register baggage and baggage handlers to update item statuses during drop-off and collection.
- **Journey Service**: Aggregates data from other services to provide a unified view of a passenger's travel progress.
- **Frontend Service**: A Server-Side Rendered (SSR) web application using Thymeleaf and HTMX, supporting both frontoffice (passengers) and backoffice (staff) operations.

## 2. Implemented Endpoints
### User Service
- `POST /auth/login`: Authenticates staff/pre-created users.
- `POST /auth/oauth2`: OAuth2 entry point for passengers.
- `GET /passengers`: List all passengers (Staff only).
- `GET /passengers/search`: Search passengers by email, name, or username.
- `GET /passengers/{id}`: Get detailed passenger profile.

### Airline Service
- `GET /airlines/{iata}/aircraft-types`: List aircraft types for an airline.
- `GET /airlines/{iata}/aircraft-types/{id}`: Verify aircraft type existence.

### Flight Service
- `POST /flights`: Create a new flight (Airline Rep only).
- `GET /flights`: Search for flights with filters (origin, destination, date).
- `GET /flights/{id}`: Get flight details.
- `PATCH /flights/{id}`: Update flight operational status (Admin only).
- `GET /airports`: List available airports.
- `GET /amenities`: List available amenities.

### Booking Service
- `POST /bookings`: Create a booking for one or more passengers.
- `GET /bookings`: Search bookings (Staff) or list own bookings (Passenger).
- `GET /bookings/{id}`: Get booking details.
- `DELETE /bookings/{id}`: Cancel a booking.
- `PATCH /bookings/{bookingId}/tickets/{ticketId}`: Assign seat/Check-in (Staff only).

### Baggage Service
- `GET /baggage/claims`: List baggage claims for the authenticated passenger.
- `GET /baggage/claims/{id}`: Get baggage claim details.
- `POST /baggage/claims`: Create a baggage claim, in order to add items to it.
- `POST /baggage/claims/{id}/items`: Register items to a baggage claim.
- `GET /baggage/claims/{id}/items`: List all items in a baggage claim.
- `PATCH /baggage/claims/{id}/receipt`: Issues a receipt to a claim.
- `PATCH /baggage/items/{id}/status`: Updates the status of an item in a claim.

### Journey Service
- `GET /journeys`: List journeys for the authenticated passenger.
- `GET /journeys/{id}`: Get journey details and history.
- `POST /journeys`: Initialize a journey tracking record.
- `PATCH /journeys/flight/{flightId}/status`: Internal update of journeys based on flight status.
- `PATCH /journeys/booking/{bookingId}/status`: Internal update of journeys based on booking status.

## 3. Security
### Authentication
- **JWT**: All internal communication and external requests 
    through the gateway use JSON Web Tokens. 
    A shared secret is used across all microservices to validate tokens.
- **OAuth2**: Integrated with GitHub and Google to allow passengers to register and login without pre-created accounts.
- **API Key**: The API Gateway enforces an `X-Api-Key` header for all requests to ensure they originate from authorized clients.

### RBAC (Role-Based Access Control)
Roles are defined in `UserRole` and enforced via Method Security (`@PreAuthorize`) and URL-based security in `SecurityConfig`:
- `ROLE_PASSENGER`: Access to flight search, booking creation, and personal journey tracking.
- `ROLE_AIRLINE_REPRESENTATIVE`: Can create flights for their specific airline.
- `ROLE_CHECKIN_AGENT`: Can look up any passenger/booking and perform seat assignments.
- `ROLE_AIRPORT_ADMIN`: Full access to update flight statuses and manage system-wide data.
- `ROLE_BAGGAGE_HANDLER`: Can access passengers baggage and update its status.

### MBAC (Model-Based Access Control)
Additional security logic ensures data privacy:
- Passengers can only view or cancel bookings they are associated with.
- Passengers can only view their own journey history.
- Airline Representatives are restricted to managing flights for their assigned airline IATA code (enforced by `IsAirlineRepresentativeForCorrectAirline`).


## 4. Database Changes
- - **Unified User Management**: An `AppUser` entity was added to the `user-service` to bridge the gap between security credentials and the domain-specific `Passenger` entity.

## 5. Change log from Part 1
- **Service Consolidation**: The original "Passenger Service" was evolved into the "User Service" to handle authentication concerns (JWT, OAuth2) alongside profile management.

---
# Phase 1
## Contents 
1. [Architecture Overview](#1-architecture-overview)
2. [Microservices and design artifacts](#2-microservices-and-design-artifacts)

    2.1. [Passenger Service](#21-passenger-service) 

    2.2. [Booking Service](#22-booking-service)
    
    2.3. [Airline Service](#23-airline-service)

    2.3. [Flight Service](#24-flight-service)
    
    2.5. [Baggage and Item Handling Service](#25-baggage-and-item-handling-service)
    
    2.6. [Journey Service](#26-journey-service)

3. [Design justifications](#3-design-justifications)

---

## 1. Architecture Overview
The Airport Management System is designed as a **microservices-based architecture** following the **database-per-service** pattern. Each microservice owns its own data model and is responsible for a specific business capability of the domain.

The system is divided into the following microservices:

- **Passenger Service**: manages passenger registration, profile information, and travel documents.
- **Booking Service**: manages bookings, tickets and seat assignment.
- **Airline Service**: manages airlines and their aircraft types.
- **Flight Service**: manages flights, schedules, intermediate stops and amenities.
- **Baggage Service**: manages baggage claims, baggage items, handling zones, transit records, and lost-and-found reports.
- **Journey Service**: provides an aggregated view of a passenger’s travel progression across booking, baggage, and flight-related events.

Since the system follows the database-per-service pattern, **cross-service relationships are not implemented as physical foreign keys**. Instead, when a service needs to reference an entity owned by another service, it stores the corresponding identifier as a **virtual foreign key (vFK)**. 

## 2. Microservices and design artifacts

### 2.1. Passenger Service
Handles registrations and profile management for passengers, including their identity documents.

#### Entity-Relationship Diagram
![Passenger Diagram](ERDiagrams/Passenger.png)

#### REST API Specification

| Method | Path                                       | Description                             |        Query Parameters        |
|:-------|:-------------------------------------------|:----------------------------------------|:------------------------------:|
| POST   | `/passengers`                              | Register a new passenger                |                                |
| GET    | `/passengers`                              | Get all passengers                      |         email, name ?          |
| GET    | `/passengers/{id}`                         | Get a passenger by ID                   |                                |
| PUT    | `/passengers/{id}`                         | Update a passenger                      |                                |
| DELETE | `/passengers/{id}`                         | Delete a passenger                      |                                |
| POST   | `/passengers/{id}/documents`               | Add a travel document                   |                                | 
| GET    | `/passengers/{id}/documents`               | Get all travel documents of a passenger | document_type, issuing_country |
| DELETE | `/passengers/{id}/documents/{document_id}` | Delete a travel document                |                                |
| PUT    | `/passengers/{id}/documents/{document_id}` | Update a travel document                |                                |


### 2.2. Booking Service
#### Entity-Relationship Diagram
![Booking Diagram](ERDiagrams/Booking.png)

The Booking Service contains the following virtual foreign keys:
- `flight_id` → virtual foreign key to `FLIGHT.id` in the Flight Service
- `passenger_id` → virtual foreign key to `PASSENGER.id` in the Passenger Service

#### REST API Specification

| Method | Path                                 | Description                                    |    Query Parameters     |
|:-------|:-------------------------------------|:-----------------------------------------------|:-----------------------:|
| POST   | `/bookings`                          | Create a new booking (single/group)            |                         |
| GET    | `/bookings`                          | Get all bookings                               | flight_id, passenger_id |
| GET    | `/bookings/{id}`                     | Get a booking by ID                            |                         |
| DELETE | `/bookings/{id}`                     | Delete a booking                               |                         |
| PUT    | `/bookings/{id}/status`              | Update booking status                          |                         |
| POST   | `/bookings/{id}/tickets`             | Check-in agent creates a ticket (assigns seat) |                         |
| GET    | `/bookings/{id}/tickets`             | Get all tickets of a booking                   |                         |
| DELETE | `/bookings/{id}/tickets/{ticket_id}` | Deletes a ticket from a booking                |                         |

### 2.3. Airline Service
#### Entity-Relationship Diagram
![Airline Diagram](ERDiagrams/Airline.png)

#### REST API Specification
| Method | Path                                   | Description                               |                 Query Parameters                  |
|:-------|:---------------------------------------|:------------------------------------------|:-------------------------------------------------:|
| POST   | `/airlines`                            | Register a new airline                    |                                                   |
| GET    | `/airlines`                            | Search for airlines                       |                       name                        |
| PUT    | `/airlines/{iata}`                     | Updates an airline                        |                                                   |
| DELETE | `/airlines/{iata}`                     | Deletes an airline                        |                                                   |
| POST   | `/airlines/{iata}/aircraft-types`      | Registers a new aircraft type             |                                                   |
| GET    | `/airlines/{iata}/aircraft-types`      | Gets all aircraft types of an airline     |                    model_name                     |
| GET    | `/airlines/{iata}/aircraft-types/{id}` | Get an aircraft type of an airline, by id |                                                   |
| PUT    | `/airlines/{iata}/aircraft-types/{id}` | Updates an aircraft type of an airline    |                                                   |
| DELETE | `/airlines/{iata}/aircraft-types/{id}` | Deletes an aircraft type of an airline    |                                                   |
| GET    | `/airlines/{iata}/flights`             | Gets the flights of an airline            | aircraft_type, departure_airport, arrival_airport |

### 2.4. Flight Service
#### Entity-Relationship Diagram
![Flight Diagram](ERDiagrams/Flight.png)

The Flight Service contains the following virtual foreign keys:
- `airline_iata_code` → virtual foreign key to `AIRLINE.iata_code` in the Airline Service
- `aircraft_type_id` → virtual foreign key to `AIRCRAFT_TYPE.id` in the Airline Service

#### REST API Specification

| Method | Path                                   | Description                           |              Query Parameters              |
|:-------|:---------------------------------------|:--------------------------------------|:------------------------------------------:|
| GET    | `/flights`                             | Search for flights                    | origin, destination, airline, date, status |
| POST   | `/flights`                             | Create a new flight                   |                                            |
| GET    | `/flights/{id}`                        | Gets a flight by ID                   |                                            |
| PUT    | `/flights/{id}`                        | Updates a flight                      |                                            |
| DELETE | `/flights/{id}`                        | Removes a flight                      |                                            |
| PUT    | `/flights/{id}/schedule`               | Update flight schedule                |                                            |
| GET    | `/flights/{id}/schedule`               | Gets flight schedule                  |                                            |
| PUT    | `/flights/{id}/status`                 | Update flight status                  |                                            |
| GET    | `/flights/{id}/status`                 | Gets flight status                    |                                            |
| POST   | `/flights/{id}/stops`                  | Add intermediate stops to a flight    |                                            |
| GET    | `/flights/{id}/stops`                  | Gets intermediate stops of a flight   |                                            |
| POST   | `/amenities`                           | Add item to global amenity catalogue  |                                            |
| GET    | `/amenities`                           | Get all amenities in global catalogue |                    name                    |
| GET    | `/amenities/{id}`                      | Get amenity by id                     |                                            |
| DELETE | `/amenities/{id}`                      | Remove amenity from global catalogue  |                                            |
| PUT    | `/amenities/{id}`                      | Update amenity in global catalogue    |                                            |
| POST   | `/flights/{id}/amenities`              | Assign an amenity to a flight         |                                            |
| GET    | `/flights/{id}/amenities`              | Get flight amenities                  |                                            |
| DELETE | `/flights/{id}/amenities/{amenity_id}` | Remove an amenity from a flight       |                                            |

### 2.5. Baggage and Item Handling Service
#### Entity-Relationship Diagram
![Baggage Diagram](ERDiagrams/Baggage.png)

The Baggage and Item Handling Service contains the following virtual foreign keys:
- `passenger_id` → virtual foreign key to `PASSENGER.id` in the Passenger Service
- `booking_id` → virtual foreign key to `BOOKING.id` in the Booking Service
- `flight_id` → virtual foreign key to `FLIGHT.id` in the Flight Service
- `reported_by_passenger_id` → virtual foreign key to `PASSENGER.id` in the Passenger Service

#### REST API Specification

| Method | Path                                | Description                                 |             Query Parameters              |
|:-------|:------------------------------------|:--------------------------------------------|:-----------------------------------------:|
| POST   | `/claims`                           | Create a new baggage claim                  |                                           |
| GET    | `/claims`                           | Get all baggage claims                      |    passenger_id, booking_id, flight_id    |
| GET    | `/claims/{id}`                      | Get a baggage claim by id                   |                                           |
| PUT    | `/claims/{id}`                      | Update a baggage claim                      |                                           |
| DELETE | `/claims/{id}`                      | Delete a baggage claim                      |                                           |
| POST   | `/claims/{id}/items`                | Register baggage items under a claim        |                                           |
| GET    | `/claims/{id}/items`                | Get all baggage items under a claim         |                                           |
| GET    | `/claims/{id}/items/{item_id}`      | Get a specific item by id under a claim     |                                           |
| PUT    | `/claims/{id}/items/{item_id}`      | Update a specific item by id under a claim  |                                           |
| DELETE | `/claims/{id}/items/{item_id}`      | Remove a specific item by id under a claim  |                                           |
| POST   | `/claims/{id}/receipt`              | Issue a receipt for a claim                 |                                           |
| POST   | `/zones`                            | Register a new handling zone                |                                           |
| GET    | `/zones`                            | Get all handling zones                      |            zone_type, terminal            |
| GET    | `/zones/{id}`                       | Get an handling zone by id                  |                                           |
| PUT    | `/zones/{id}`                       | Update an handling zone                     |                                           |
| DELETE | `/zones/{id}`                       | Delete an handling zone                     |                                           |
| POST   | `/items/{id}/transits`              | Record a transit event for an item          |                                           |
| GET    | `/items/{id}/transits`              | Get all transit events for an item          |              handle_zone_id               |
| GET    | `/items/{id}/transits/{transit_id}` | Get a specific transit event for an item    |                                           |
| PUT    | `/items/{id}/transits/{transit_id}` | Update a specific transit event for an item |                                           |
| DELETE | `/items/{id}/transits/{transit_id}` | Remove a specific transit event for an item |                                           |
| POST   | `/lost-and-found`                   | Log a missing or unclaimed item             |                                           |
| GET    | `/lost-and-found`                   | Get all lost and found items                | reported_by_passenger_id, item_id, status |
| GET    | `/lost-and-found/{id}`              | Get a specific lost and found item          |                                           |
| PUT    | `/lost-and-found/{id}`              | Update a specific lost and found item       |                                           |
| DELETE | `/lost-and-found/{id}`              | Remove a specific lost and found item       |                                           |
| PUT    | `/lost-and-found/{id}/match`        | Link a lost report to a baggage item        |                                           |


### 2.6. Journey Service

#### Entity-Relationship Diagram
![Journey Diagram](ERDiagrams/Journey.png)

The Journey Service contains the following virtual foreign keys:
- `passenger_id` → virtual foreign key to `PASSENGER.id` in the Passenger Service
- `booking_id` → virtual foreign key to `BOOKING.id` in the Booking Service
- `flight_id` → virtual foreign key to `FLIGHT.id` in the Flight Service

#### REST API Specification
| Method | Path                     | Description                      |  Query Parameters   |
|:-------|:-------------------------|:---------------------------------|:-------------------:|
| POST   | `/journeys`              | Creates a journey                |                     |
| GET    | `/journeys`              | Gets all journeys                | passenger_id, state |
| GET    | `/journeys/{id}`         | Gets current journey state by id |                     |
| GET    | `/journeys/{id}/history` | Gets journey phases history      |                     |
| PUT    | `/journeys/{id}/state`   | Updates current journey state    |                     |


## 3. Design justifications
The proposed architecture adopts a Database-per-Service pattern to ensure high cohesion, loose coupling, and independent scalability for each service.
The following main architectural and design decisions were made:

### 3.1. Strict Microservice Boundaries and Virtual Foreign Keys
By following the database-per-service pattern, no microservice directly accesses another microservice's database. 
This eliminates the possibility of using physical database constrains (such as foreign keys) across service. 
Instead, we used Virtual Foreign Keys (vFKs) to represent relationships between entities owned by different services.
For example, the BOOKING entity stores a passenger_id, but the database does not enforce referential integrity against the PASSENGER table in the Passenger Service.
This ensures that the Booking Service remains operational and can be scaled or deployed independently, even if the Passenger Service is unavailable.

### 3.2. Separation of Airline and Flight Contexts
The domain dictates that airlines act as the main structures declaring fleets, while flights manage operation, schedules, and amenities.
By decoupling the Airline Service from the Flight Service, we can separate the concerns of airline management (fleet, aircraft types) from the operational aspects of flights (schedules, stops, amenities).
This prevents the core organization catalogue of airlines and aircraft types from being bottleneck by heavy read/write operations during flight scheduling or status updates.

### 3.3 The Journey Service as an Aggregator
The domain requires tracking a passenger's end-to-end travel experience (from BOOKED to COMPLETED). 
Fetching this state synchronously would require complex, highly coupled API queries across the Booking, Flight, and Baggage services. 
To solve this, the Journey Service was designed as an independent service that aggregates the data from the other services.
It maintains its own record of the journey state and phase history. 
In a complete implementation, this service would asynchronously "consume" events (e.g. "Ticket Assigned" from Booking, "Baggage Dropped" from Baggage, etc.) and update its own state accordingly.

### 3.4. Transit as immutable events in Baggage Service
Rather than maintaining an array of zones inside a single baggage entity, the architecture uses a TRANSIT_RECORD table. 
This approach acts as an event log, fulfilling the requirement to record every single movement through handling zones accurately.
It preserves all historical data, makes querying a bag's complete path a trivial operation, and prevents concurrency issues that might happen
from continuously updating a single baggage item record.

### 3.5. Nullable Relationships for Lost and Found Items
The LOST_AND_FOUND entity features an option (0..1) relationship to BAGGAGE_ITEM, represented by a nullable baggage_item_id column.
This correctly models the real-world scenario where a passenger reports a missing item before the airport staff physically locates and identifies it in the system.
The relationship is only established once a formal match occurs, allowing lost reports to exist independently in the intermediate time.
