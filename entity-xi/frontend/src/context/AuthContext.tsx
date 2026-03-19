import { createContext } from 'react';
import type { CreateUserRequest, LoginRequest, token } from '../types/auth';

/**
 * AuthContext provides a way to manage user authentication state across the application. It includes functions for logging in, registering, and logging out users, as well as storing the authentication token in localStorage for persistence. The useAuth hook allows components to easily access the authentication context and perform authentication-related actions.
 */
interface AuthContextProps {
    token: token;
    isAuthenticated: boolean;
    isAdmin: boolean;
    login: (credentials: LoginRequest) => Promise<void>;
    register: (credentials: CreateUserRequest) => Promise<void>;
    logout: () => void;

}

export const AuthContext = createContext<AuthContextProps | undefined>(undefined);