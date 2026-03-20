import { useState, type FormEvent } from "react";
import "../styles/authStyles.css";
import type { CreateUserRequest, LoginRequest } from "../types/auth";

interface LoginAuthFormProps {
    title: string;
    buttonText: string;
    isRegister?: false;
    onSubmit: (credentials: LoginRequest) => Promise<void>;
}

interface RegisterAuthFormProps {
    title: string;
    buttonText: string;
    isRegister: true;
    onSubmit: (credentials: CreateUserRequest) => Promise<void>;
}

type AuthFormProps = LoginAuthFormProps | RegisterAuthFormProps;

/**
 * The AuthForm component renders a form for user authentication (login or register).
 * @param title - The title of the form (e.g., "Login" or "Register").
 * @param buttonText - The text to display on the submit button (e.g., "Login" or "Register").
 * @param isRegister - Indicates if the form is used for registration to conditionally show the confirm password field.
 * @param onSubmit - The function to call when the form is submitted, which takes the user's credentials as an argument.
 * @returns A JSX element representing the authentication form, including input fields for username and password, and a submit button. The form also handles errors and displays an error message if the authentication process fails.
 */
const AuthForm = (props: AuthFormProps) => {
    const { title, buttonText } = props;
    const isRegister = props.isRegister === true;
    const [credentials, setCredentials] = useState<LoginRequest>({ username: "", password: "" });
    const [confirmPassword, setConfirmPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [message, setMessage] = useState<string | null>(null);

    const handleSubmit = async (e: FormEvent) => {
        e.preventDefault();
        setMessage(null);
        setError(null);
        
        if (isRegister && credentials.password !== confirmPassword) {
            setError("Passwords do not match");
            return;
        }

        try {
            if (props.isRegister) {
                const registerPayload: CreateUserRequest = {
                    ...credentials,
                    role: "USER",
                };
                await props.onSubmit(registerPayload);
            } else {
                await props.onSubmit(credentials);
            }
            setMessage("Authentication successful!");
            setError(null);
            setCredentials({ username: "", password: "" });
            setConfirmPassword("");
        } catch (err: unknown) {
            setError(err instanceof Error ? err.message : "An unknown error occurred");
            setMessage(null);
            setCredentials({ username: "", password: "" });
            setConfirmPassword("");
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
                {isRegister && (
                    <input
                        type="password"
                        placeholder="Confirm Password"
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                        required
                    />
                )}
                <button type="submit">{buttonText}</button>
            </form>
            {message && <div className="success">{message}</div>}
        </div>
    );
};

export default AuthForm;
