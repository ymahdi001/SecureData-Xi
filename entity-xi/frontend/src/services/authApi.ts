import type { CreateUserRequest, LoginRequest, LoginResponse } from "../types/auth";
import { api } from "./api";

/**
 * This service provides functions to interact with the backend API for user authentication.
 * 
 * @returns An object containing the login and register function for making API requests related to user authentication.
 */
export const authApi = {
    /**
     * Logs in a user by sending their credentials to the backend API.
     * @param username - The username of the user.
     * @param password - The password of the user.
     * @returns A promise that resolves to the authentication token if login is successful.
     */
    login: async (credentials: LoginRequest): Promise<LoginResponse> => {
        const response = await api().post<LoginResponse>('/auth/login', credentials);
        return response;
    },

    /**
     * Registers a new user by sending their credentials to the backend API.
     * @param username - The username of the new user.
     * @param password - The password of the new user.
     * @returns A promise that resolves to a success message if registration is successful.
     */
    register: async (credentials: CreateUserRequest): Promise<void> => {
        const response = await api().post<void>('/register', credentials, false);
        return response;
    }
}