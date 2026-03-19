/** The token type represents the authentication token that is stored in localStorage after a successful login. It can be a string or null if the user is not authenticated. */
export type token = string | null;

export interface AuthRequest {
    username: string;
    password: string;
}


export interface LoginResponse {
    token: string;
}