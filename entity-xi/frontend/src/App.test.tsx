import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { MemoryRouter } from 'react-router-dom';
import App from './App';
import { AuthContext } from './context/AuthContext';

vi.mock('./components/DataDeposit', () => ({
  DataDeposit: () => <div>deposit-view</div>,
}));

vi.mock('./components/DeleteData', () => ({
  DeleteData: () => <div>delete-view</div>,
}));

vi.mock('./components/AdminUserCreation', () => ({
  AdminUserCreation: () => <div>admin-user-creation-view</div>,
}));

describe('App', () => {
  it('shows the create user action for admin users', () => {
    render(
      <AuthContext.Provider
        value={{
          token: 'token',
          isAuthenticated: true,
          isAdmin: true,
          login: async () => {},
          register: async () => {},
          logout: () => {},
        }}
      >
        <MemoryRouter>
          <App />
        </MemoryRouter>
      </AuthContext.Provider>,
    );

    fireEvent.click(screen.getByRole('button', { name: 'Create User' }));

    expect(screen.getByText('admin-user-creation-view')).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Create User' })).not.toBeInTheDocument();
  });

  it('hides the create user action for non-admin users', () => {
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
        <MemoryRouter>
          <App />
        </MemoryRouter>
      </AuthContext.Provider>,
    );

    expect(screen.queryByRole('button', { name: 'Create User' })).not.toBeInTheDocument();
  });
});