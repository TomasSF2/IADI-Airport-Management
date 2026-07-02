import type { JourneyStatus } from '../models/journey.model';

export interface JourneyHistoryDTO {
    id: string | null;
    stateReached: JourneyStatus;
    timestamp: string;
}

export interface JourneyDTO {
    id: string;
    bookingId: string;
    passengerId: string;
    flightId: string;
    travelDate: string;
    status: JourneyStatus;
    flightNumber: string | null;
    createdAt: string;
    history: JourneyHistoryDTO[];
}

export interface CreateJourneyRequest {
    bookingId: string;
}

export interface UpdateJourneyStatusRequest {
    status: JourneyStatus;
}
