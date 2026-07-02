export const FlightStatus = {
    SCHEDULED: 'SCHEDULED',
    DELAYED: 'DELAYED',
    BOARDING: 'BOARDING',
    DEPARTED: 'DEPARTED',
    ARRIVED: 'ARRIVED',
    CANCELLED: 'CANCELLED',
} as const;
export type FlightStatus =
    (typeof FlightStatus)[keyof typeof FlightStatus];

export interface Airport {
    iataCode: string;
    name: string;
    city: string;
    country: string;
}

export interface Flight {
    flightNumber: string;
    airlineName: string;
    airlineIataCode: string;
    originAirport: Airport;
    destinationAirport: Airport;
    scheduledDeparture: string;
    scheduledArrival: string;
    status: FlightStatus;
}
