import { getToken } from './authService';
import type {
    BaggageClaimDTO,
    BaggageItemDTO,
    OpenBaggageClaimRequest,
    RegisterBaggageItemRequest
} from "./baggageService.dto.ts";
import type {ItemStatus} from "../models/baggage.model.ts";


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

const extractError = async (response: Response, fallback: string): Promise<string> => {
    const raw = await response.text();
    if (!raw) return fallback;
    try {
        const parsed = JSON.parse(raw);
        return parsed.message || parsed.error || raw;
    } catch {
        return raw;
    }
};

export const getClaims = async (params: {
    passengerId?: string;
    bookingId?: string;
    flightId?: string;
}): Promise<BaggageClaimDTO[]> => {
    let url = `${API_BASE_URL}/baggages/claims`;
    const searchParams = new URLSearchParams();
    if (params.passengerId) searchParams.append('passengerId', params.passengerId);
    if (params.bookingId) searchParams.append('bookingId', params.bookingId);
    if (params.flightId) searchParams.append('flightId', params.flightId);

    if (searchParams.toString()) {
        url += `?${searchParams.toString()}`;
    }

    const response = await fetch(url, {
        headers: getHeaders()
    });

    if (!response.ok) {
        throw new Error('Failed to fetch baggage claims');
    }

    return await response.json();
};

export const openClaim = async (request: OpenBaggageClaimRequest): Promise<BaggageClaimDTO> => {
    const response = await fetch(`${API_BASE_URL}/baggages/claims`, {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(request)
    });

    if (!response.ok) {
        throw new Error(await extractError(response, 'Failed to open baggage claim'));
    }

    return await response.json();
};

export const registerBaggageItem = async (
    claimId: string,
    request: RegisterBaggageItemRequest
): Promise<BaggageItemDTO> => {
    const response = await fetch(`${API_BASE_URL}/baggages/claims/${claimId}/items`, {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(request)
    });

    if (!response.ok) {
        throw new Error(await extractError(response, 'Failed to register baggage item'));
    }

    return await response.json();
};

export const updateBaggageItemStatus = async (itemId: string, status: ItemStatus): Promise<BaggageItemDTO> => {
    const response = await fetch(`${API_BASE_URL}/baggages/items/${itemId}/status`, {
        method: 'PATCH',
        headers: getHeaders(),
        body: JSON.stringify({ status })
    });

    if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to update baggage item status');
    }

    return await response.json();
};
