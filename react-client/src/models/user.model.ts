export const UserRole = {
    ROLE_PASSENGER: 'ROLE_PASSENGER',
    ROLE_AIRPORT_ADMIN: 'ROLE_AIRPORT_ADMIN',
    ROLE_AIRLINE_REPRESENTATIVE: 'ROLE_AIRLINE_REPRESENTATIVE',
    ROLE_CHECKIN_AGENT: 'ROLE_CHECKIN_AGENT'
} as const;
export type UserRole =
    (typeof UserRole)[keyof typeof UserRole];

export interface User {
    username: string;
    role: UserRole;
    airlineIataCode?: string;
}

export interface JwtPayload {
    sub: string;
    roles: UserRole[];
    passengerId?: string;
    airlineIataCode?: string;
    iat: number;
    exp: number;
}
