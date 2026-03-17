export interface LoginRequest {
    username: string;
    password: string;
}

export interface LoginResponse {
    token: string;
}

export interface CreateUserRequest {
    username: string;
    password: string;
    role: 'USER' | 'ADMIN';
}