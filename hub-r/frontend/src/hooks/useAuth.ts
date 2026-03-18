import { useContext } from "react";
import { AuthContext } from "../contexts/authContext";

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
