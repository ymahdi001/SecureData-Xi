import { useAuth } from "../contexts/authProvider";
import AuthForm from "../components/AuthForm";


/**
 * The Register component renders a registration form using the AuthForm component. 
 * @returns 
 */
const Register = () => { 
    const { register } = useAuth();

    return <AuthForm title="Register" buttonText="Register" isRegister onSubmit={register} />;
};

export default Register;