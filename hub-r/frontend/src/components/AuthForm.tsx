import { useState, type FormEvent } from "react";
import "../styles/authStyles.css";
import type { AuthRequest } from "../types/auth";

interface AuthFormProps {
    title: string;
    buttonText: string;
    onSubmit: (credentials: AuthRequest) => Promise<void>;
}

/**
 * The AuthForm component renders a form for user authentication (login or register).
 * @param title - The title of the form (e.g., "Login" or "Register").
 * @param buttonText - The text to display on the submit button (e.g., "Login" or "Register").
 * @param onSubmit - The function to call when the form is submitted, which takes the user's credentials as an argument.
 * @returns A JSX element representing the authentication form, including input fields for username and password, and a submit button. The form also handles errors and displays an error message if the authentication process fails.
 */
const AuthForm = ({ title, buttonText, onSubmit }: AuthFormProps) => {
    const [credentials, setCredentials] = useState<AuthRequest>({ username: "", password: "" });
    const [error, setError] = useState<string | null>(null);
    const [message, setMessage] = useState<string | null>(null);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setMessage(null);
        setError(null);
        try {
            await onSubmit(credentials);
            setMessage("Authentication successful!");
            setError(null);
            credentials.username = "";
            credentials.password = "";
        } catch (err: unknown) {
            setError(err instanceof Error ? err.message : "An unknown error occurred");
            setMessage(null);
        }
    };

    return (
        <div className="container">
            <h2>{title}</h2>
            {error && <div className="error">{error}</div>}
            <form onSubmit={handleSubmit} className="auth-form">
                <input
                    type="text"
                    placeholder="Username"
                    value={credentials.username}
                    onChange={(e) => setCredentials({ ...credentials, username: e.target.value })}
                    required
                />
                <input
                    type="password"
                    placeholder="Password"
                    value={credentials.password}
                    onChange={(e) => setCredentials({ ...credentials, password: e.target.value })}
                    required
                />
                <button type="submit">{buttonText}</button>
            </form>
            {message && <div className="success">{message}</div>}
        </div>
    );
};

export default AuthForm;
