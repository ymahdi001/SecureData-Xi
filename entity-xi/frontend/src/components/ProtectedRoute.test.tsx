import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import { ProtectedRoute } from './ProtectedRoute';

describe('ProtectedRoute', () => {
  it('redirects unauthenticated users to login page', () => {
    render(
      <AuthContext.Provider
        value={{
          token: null,
          isAuthenticated: false,
          isAdmin: false,
          login: async () => {},
          register: async () => {},
          logout: () => {},
        }}
      >
        <MemoryRouter initialEntries={['/private']}>
          <Routes>
            <Route path="/login" element={<div>login-page</div>} />
            <Route
              path="/private"
              element={
                <ProtectedRoute>
                  <div>private-page</div>
                </ProtectedRoute>
              }
            />
          </Routes>
        </MemoryRouter>
      </AuthContext.Provider>,
    );

    expect(screen.getByText('login-page')).toBeInTheDocument();
    expect(screen.queryByText('private-page')).not.toBeInTheDocument();
  });

  it('renders protected content when user is authenticated', () => {
    render(
      <AuthContext.Provider
        value={{
          token: 'token',
          isAuthenticated: true,
          isAdmin: false,
          login: async () => {},
          register: async () => {},
          logout: () => {},
        }}
      >
        <MemoryRouter initialEntries={['/private']}>
          <Routes>
            <Route path="/login" element={<div>login-page</div>} />
            <Route
              path="/private"
              element={
                <ProtectedRoute>
                  <div>private-page</div>
                </ProtectedRoute>
              }
            />
          </Routes>
        </MemoryRouter>
      </AuthContext.Provider>,
    );

    expect(screen.getByText('private-page')).toBeInTheDocument();
    expect(screen.queryByText('login-page')).not.toBeInTheDocument();
  });
});
