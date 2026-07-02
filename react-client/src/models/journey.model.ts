export const JourneyStatus = {
    BOOKED: 'BOOKED',
    CHECKED_IN: 'CHECKED_IN',
    BAGGAGE_DROPPED: 'BAGGAGE_DROPPED',
    IN_FLIGHT: 'IN_FLIGHT',
    ARRIVED: 'ARRIVED',
    COMPLETED: 'COMPLETED',
    CANCELLED: 'CANCELLED'
} as const;
export type JourneyStatus =
    (typeof JourneyStatus)[keyof typeof JourneyStatus];

export interface JourneyHistory {
    id: string | null;
    stateReached: JourneyStatus;
    timestamp: string;
}

export interface Journey {
    id: string;
    bookingId: string;
    passengerId: string;
    flightId: string;
    travelDate: string;
    status: JourneyStatus;
    flightNumber: string | null;
    createdAt: string;
    history: JourneyHistory[];
}
