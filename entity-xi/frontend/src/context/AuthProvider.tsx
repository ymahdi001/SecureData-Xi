import { useState, type ReactNode } from "react";
import { authApi } from "../services/authApi";
import type { CreateUserRequest, LoginRequest, token } from "../types/auth";
import { AuthContext } from "./AuthContext";



/** The AuthProvider component wraps the application and provides the authentication context to its children. 
 * It manages the authentication state, including the token and functions for logging in, registering, and logging out users. 
 * The token is stored in sessionStorage to maintain the user's authenticated state across page reloads.
 * 
 * @param children - The child components that will have access to the authentication context.
 * @returns The AuthContext.Provider component that wraps the children and provides the authentication context.
 */
export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [token, setToken] = useState<token>(sessionStorage.getItem('token'));

    const isAuthenticated = Boolean(token);

    const isAdmin = (() => {
        if (!token) {
            return false;
        }

        try {
            const payload = token.split('.')[1];
            if (!payload) {
                return false;
            }

            const decodedPayload = JSON.parse(atob(payload.replace(/-/g, '+').replace(/_/g, '/')));
            const roleClaim = decodedPayload.role ?? decodedPayload.roles ?? decodedPayload.authorities;

            if (Array.isArray(roleClaim)) {
                return roleClaim.some((role) => typeof role === 'string' && role.toUpperCase().includes('ADMIN'));
            }

            if (typeof roleClaim === 'string') {
                return roleClaim.toUpperCase().includes('ADMIN');
            }

            return false;
        } catch {
            return false;
        }
    })();

    const login = async (credentials: LoginRequest) => {
        const response = await authApi.login(credentials);
        setToken(response.token);
        sessionStorage.setItem('token', response.token);
    };

    const register = async (credentials: CreateUserRequest) => {
        await authApi.register(credentials);
    };

    const logout = () => {
        setToken(null);
        sessionStorage.removeItem('token');
    };

    return (
        <AuthContext.Provider value={{ token, isAuthenticated, isAdmin, login, register, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

