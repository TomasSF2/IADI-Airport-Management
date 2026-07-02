# User Story to Microservice Mapping

This document maps the user stories to the microservices responsible for their implementation, based on the `ARCHITECTURE.md` design.

| User Story                                                                                                                        | Microservice        |
|:----------------------------------------------------------------------------------------------------------------------------------|:--------------------|
| As an Airline Representative, I want to create flights so that they can be booked by passengers.                                  | `flight-service`    |
| As a Passenger, I want to search for flights by origin, destination, and travel date so that I can plan my trip.                  | `flight-service`    |
| As a Passenger, I want to create a booking for a flight so that I can reserve my travel.                                          | `booking-service`   |
| As a Passenger, I want to include multiple passengers in a booking so that I can travel in a group.                               | `booking-service`   |
| As a Passenger, I want to access bookings I am associated with so that I can view my travel details.                              | `booking-service`   |
| As a Passenger, I want to cancel a booking I created.                                                                             | `booking-service`   |
| As a Check-in Agent, I want to look up passengers so that I can assist them.                                                      | `passenger-service` |
| As a Check-in Agent, I want to look up bookings so that I can manage check-in operations.                                         | `booking-service`   |
| As a Check-in Agent, I want to check in passengers with existing bookings by assigning them seats and issuing tickets.            | `booking-service`   |
| As an Airport Administrator, I want to update a flight’s operational status so that its real-time progress is accurately tracked. | `flight-service`    |
| As a Passenger, I want to view my journeys so that I can track my travel progress.                                                | `journey-service`   |
| As a Passenger, I want to view the details of my current journey so that I know my current status.                                | `journey-service`   |

## Additional Microservices
The following microservices were identified in `ARCHITECTURE.md` but are not directly referenced by the initial user stories. They will still be created as modules to support the full system architecture:
- `airline-service`: Manages airlines and aircraft types.
- `baggage-service`: Manages baggage claims, items, and transit records.
