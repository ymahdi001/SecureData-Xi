import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { AuthContext } from '../contexts/authContext';
import { ProtectedRoute } from './ProtectedRoute';

describe('ProtectedRoute', () => {
    it('redirects to login if no token is present', () => {
        render(
            <AuthContext.Provider value={{ token: null, login: () => Promise.resolve(), logout: () => {}, register: () => Promise.resolve() }}>
                <MemoryRouter initialEntries={['/protected']}>
                    <Routes>
                        <Route path="/login" element={<div>Login Page</div>} />
                        <Route path="/protected" element={<ProtectedRoute><div>Protected Content</div></ProtectedRoute>} />
                    </Routes>
                </MemoryRouter>
            </AuthContext.Provider>
        );

        expect(screen.getByText('Login Page')).toBeInTheDocument();
    });
                
    it('renders children if token is present', () => {
        render(
            <AuthContext.Provider value={{ token: 'valid-token', login: () => Promise.resolve(), logout: () => {}, register: () => Promise.resolve() }}>
                <MemoryRouter initialEntries={['/protected']}>
                    <Routes>
                        <Route path="/login" element={<div>Login Page</div>} />
                        <Route path="/protected" element={<ProtectedRoute><div>Protected Content</div></ProtectedRoute>} />
                    </Routes>
                </MemoryRouter>
            </AuthContext.Provider>
        );

        expect(screen.getByText('Protected Content')).toBeInTheDocument();
    });
});