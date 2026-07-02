import { FlightStatus } from '../models/flight.model';

export interface FlightScheduleDTO {
    plannedDeparture: string; // "HH:mm" or "HH:mm:ss"
    plannedArrival: string;
    daysOfOperations: string[];
}

export interface IntermediateStopDTO {
    airportCode: string;
    stopOrder: number;
}

export interface AmenityDTO {
    id?: string;
    name: string;
    description: string;
}

export interface FlightDTO {
    id?: string;
    flightNumber: string;
    airlineIataCode: string;
    aircraftTypeId: string;
    departureAirportCode: string;
    arrivalAirportCode: string;
    status: FlightStatus;
    schedule: FlightScheduleDTO;
    intermediateStops?: IntermediateStopDTO[];
    amenityIds?: string[];
    amenities?: AmenityDTO[];
}

export interface AirportDTO {
    code: string;
    name: string;
    city: string;
    country: string;
}

export interface AircraftTypeDTO {
    id: string;
    modelName: string;
    airlineIataCode: string;
}
