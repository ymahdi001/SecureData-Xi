import { useNavigate } from "react-router-dom";
import AuthForm from "../components/AuthForm";
import { useAuth } from "../contexts/authProvider";

/**
 * The Login component renders a login form using the AuthForm component. 
 * @returns 
 */
const Login = () => { 
    const { login } = useAuth();
    const navigate = useNavigate();

    const handleLogin = async (credentials: { username: string; password: string }) => {
        await login(credentials);
        navigate('/');
    };

    return (
        <>
            <div className="header">
                <h1>Data NoCenter</h1>
            </div>
            <AuthForm title="Login" buttonText="Login" onSubmit={handleLogin} />
        </>
    );
};

export default Login;