import type { ReactNode } from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../contexts/authProvider';

interface ProtectedRouteProps {
    children: ReactNode;
}

/**
 * ProtectedRoute component ensures that only authenticated users can access certain routes.
 * If the user is not authenticated (no token), they are redirected to the login page.
 */
export const ProtectedRoute = ({ children }: ProtectedRouteProps) => {
    const { token } = useAuth();

    if (!token) {
        return <Navigate to="/login" replace />;
    }

    return <>{children}</>;
};
