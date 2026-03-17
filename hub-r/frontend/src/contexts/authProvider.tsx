import { createContext, useContext, useState, type ReactNode } from "react";
import { authApi } from "../services/authApi";
import type { AuthRequest, token } from "../types/auth";

/**
 * AuthContext provides a way to manage user authentication state across the application. It includes functions for logging in, registering, and logging out users, as well as storing the authentication token in localStorage for persistence. The useAuth hook allows components to easily access the authentication context and perform authentication-related actions.
 */
interface AuthContextProps {
    token: token;
    login: (credentials: AuthRequest) => Promise<void>;
    register: (credentials: AuthRequest) => Promise<void>;
    logout: () => void;
}

const AuthContext = createContext<AuthContextProps | undefined>(undefined);

/** The AuthProvider component wraps the application and provides the authentication context to its children. 
 * It manages the authentication state, including the token and functions for logging in, registering, and logging out users. 
 * The token is stored in sessionStorage to maintain the user's authenticated state across page reloads.
 * 
 * @param children - The child components that will have access to the authentication context.
 * @returns The AuthContext.Provider component that wraps the children and provides the authentication context.
 */
export const AuthProvider = ({ children }: { children: ReactNode }) => {
    const [token, setToken] = useState<token>(sessionStorage.getItem('token'));

    const login = async (credentials: AuthRequest) => {
        const response = await authApi.login(credentials);
        setToken(response.token);
        sessionStorage.setItem('token', response.token);
    };

    const register = async (credentials: AuthRequest) => {
        await authApi.register(credentials);
    };

    const logout = () => {
        setToken(null);
        sessionStorage.removeItem('token');
    };

    return (
        <AuthContext.Provider value={{ token, login, register, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

/**
 * The useAuth hook provides an easy way for components to access the authentication context. It ensures that the hook is used within an AuthProvider and throws an error if it is not. 
 * This allows components to call authentication functions like login, register, and logout, as well as access the current authentication token.
 * @returns The authentication context, including the current token and authentication functions.
 */
export const useAuth = () => {
    const context = useContext(AuthContext);
    if (!context) {
        throw new Error("useAuth must be used within an AuthProvider");
    }
    return context;
}
