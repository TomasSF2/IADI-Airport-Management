export interface LoginRequest {
    username: string;
    password?: string;
}

export interface LoginResponse {
    token: string;
}

export interface OAuthLoginRequest {
    provider: string;
    providerId: string;
    email: string;
    name: string;
    preferredUsername: string;
}
