import { getToken } from './authService';
import type { PassengerDTO } from './passengerService.dto';

const API_BASE_URL = 'http://localhost:8080';

export const getPassengerById = async (id: string): Promise<PassengerDTO> => {
    const response = await fetch(`${API_BASE_URL}/passengers/${id}`, {
        headers: {
            'Authorization': `Bearer ${getToken()}`
        }
    });

    if (!response.ok) {
        throw new Error('Failed to fetch passenger details');
    }

    return await response.json();
};

export const searchPassengers = async (params: { email?: string; name?: string; username?: string }): Promise<PassengerDTO[]> => {
    const query = new URLSearchParams(params as any).toString();
    const response = await fetch(`${API_BASE_URL}/passengers?${query}`, {
        headers: {
            'Authorization': `Bearer ${getToken()}`
        }
    });

    if (!response.ok) {
        throw new Error('Failed to search passengers');
    }

    return await response.json();
};
