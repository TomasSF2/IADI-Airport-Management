import { getToken } from './authService';
import type { FlightDTO } from './flightService.dto';
import { FlightStatus } from '../models/flight.model';

const API_BASE_URL = 'http://localhost:8080';

const getHeaders = () => {
    const headers: Record<string, string> = {
        'Content-Type': 'application/json',
        'X-Api-Key': 'my-secret-api-key', // Enforce gateway API key just in case TODO move to env
    };
    const token = getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    return headers;
};

export const getAllFlights = async (
    origin?: string,
    destination?: string,
    travelDate?: string
): Promise<FlightDTO[]> => {
    let url = `${API_BASE_URL}/flights`;
    const params = new URLSearchParams();
    if (origin) params.append('origin', origin);
    if (destination) params.append('destination', destination);
    if (travelDate) params.append('travelDate', travelDate);
    
    if (params.toString()) {
        url += `?${params.toString()}`;
    }

    const response = await fetch(url, {
        headers: getHeaders()
    });

    if (!response.ok) {
        throw new Error('Failed to fetch flights');
    }

    return await response.json();
};

export const getFlightById = async (id: string): Promise<FlightDTO> => {
    const response = await fetch(`${API_BASE_URL}/flights/${id}`, {
        headers: getHeaders()
    });

    if (!response.ok) {
        throw new Error('Failed to fetch flight details');
    }

    return await response.json();
};

export const updateFlightStatus = async (id: string, status: FlightStatus): Promise<FlightDTO> => {
    const response = await fetch(`${API_BASE_URL}/flights/${id}?status=${status}`, {
        method: 'PATCH',
        headers: getHeaders()
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to update flight status');
    }

    return await response.json();
};
