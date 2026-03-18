import { createContext } from 'react';
import type { LoginRequest, token } from '../types/auth';

/**
 * AuthContext provides a way to manage user authentication state across the application. It includes functions for logging in, registering, and logging out users, as well as storing the authentication token in localStorage for persistence. The useAuth hook allows components to easily access the authentication context and perform authentication-related actions.
 */
interface AuthContextProps {
    token: token;
    login: (credentials: LoginRequest) => Promise<void>;
    register: (credentials: LoginRequest) => Promise<void>;
    logout: () => void;
}

export const AuthContext = createContext<AuthContextProps | undefined>(undefined);