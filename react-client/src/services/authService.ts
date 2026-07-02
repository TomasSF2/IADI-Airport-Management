import type { LoginRequest, LoginResponse } from './authService.dto';

const API_BASE_URL = 'http://localhost:8080';

export const saveToken = (token: string) => {
    sessionStorage.setItem('token', token);
};

export const getToken = () => {
    return sessionStorage.getItem('token');
};

export const isAuthenticated = () => {
    return !!getToken();
};

export const logout = () => {
    sessionStorage.removeItem('token');
    window.location.href = '/app/login';
};

export const getClaims = () => {
    const token = getToken();
    if (!token) return null;
    try {
        const payload = token.split('.')[1];
        return JSON.parse(window.atob(payload));
    } catch (e) {
        return null;
    }
};

export const getRoles = (): string[] => {
    const claims = getClaims();
    return claims?.roles || [];
};

export const hasRole = (role: string) => {
    return getRoles().includes(role);
};

export const loginWithCredentials = async (request: LoginRequest): Promise<LoginResponse> => {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
        method: 'POST',
        headers: { 
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(request)
    });
    
    if (!response.ok) {
        const error = await response.json().catch(() => ({ message: 'Login failed' }));
        throw new Error(error.message || 'Login failed');
    }
    
    return await response.json();
};

export const loginWithOAuth = (provider: string) => {
    window.location.href = `http://localhost:8090/auth/oauth2/start?provider=${provider}&origin=${window.location.origin}`;
};
