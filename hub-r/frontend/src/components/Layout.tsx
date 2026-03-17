import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/authProvider';

/**
 * Extracts roles from a JWT token.
 * @param token 
 * @returns list of roles or an empty array if no roles are found or if the token is invalid.
 */
const getRolesFromToken = (token: string | null): string[] => {
    if (!token) {
        return [];
    }

    try {
        const payload = token.split('.')[1];
        if (!payload) {
            return [];
        }

        const normalizedPayload = payload.replace(/-/g, '+').replace(/_/g, '/');
        const decodedPayload = atob(normalizedPayload);
        const parsedPayload = JSON.parse(decodedPayload) as {
            role?: string | string[];
            roles?: string | string[];
        };

        const roles = parsedPayload.roles ?? parsedPayload.role;
        if (!roles) {
            return [];
        }

        console.log('Extracted roles from token:', roles);
        return Array.isArray(roles) ? roles : [roles];
    } catch {
        return [];
    }
};

/**
 * Layout component provides the main structure with header navigation.
 * Uses Outlet to render child routes.
 */
const Layout = () => {
    const { token, logout } = useAuth();
    const navigate = useNavigate();
    const isAdmin = getRolesFromToken(token).includes('ADMIN');

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <>
            <div className="header">
                <h1>Data NoCenter</h1>
                <div className="right-header">
                    <Link to="/">
                        <button>Search</button>
                    </Link>
                    {isAdmin && (
                        <Link to="/register">
                            <button>Register</button>
                        </Link>
                    )}
                    <button onClick={handleLogout}>Logout</button>
                </div>
            </div>
            <Outlet />
        </>
    );
};

export default Layout;
