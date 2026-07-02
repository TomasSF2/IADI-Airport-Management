import { getToken } from './authService';
import type { JourneyDTO } from './journeyService.dto';

const API_BASE_URL = 'http://localhost:8080';

export const getMyJourneys = async (): Promise<JourneyDTO[]> => {
    const response = await fetch(`${API_BASE_URL}/journeys`, {
        headers: {
            'Authorization': `Bearer ${getToken()}`
        }
    });

    if (!response.ok) {
        throw new Error('Failed to fetch journeys');
    }

    return await response.json();
};

export const getJourneyById = async (id: string): Promise<JourneyDTO> => {
    const response = await fetch(`${API_BASE_URL}/journeys/${id}`, {
        headers: {
            'Authorization': `Bearer ${getToken()}`
        }
    });

    if (!response.ok) {
        throw new Error('Failed to fetch journey details');
    }

    return await response.json();
};
