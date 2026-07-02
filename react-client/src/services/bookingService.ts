import { getToken } from './authService';
import type {PassengerDTO} from "./bookingService.dto.ts";

const API_BASE_URL = 'http://localhost:8080';

const getHeaders = () => {
    const headers: Record<string, string> = {
        'Content-Type': 'application/json',
        'X-Api-Key': 'my-secret-api-key',
    };
    const token = getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }
    return headers;
};

export const getPassengerById = async (id: string): Promise<PassengerDTO> => {
    const response = await fetch(`${API_BASE_URL}/passengers/${id}`, {
        headers: getHeaders()
    });

    if (!response.ok) {
        throw new Error('Failed to fetch passenger details');
    }

    return await response.json();
};
