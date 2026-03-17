import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from '../context/AuthContext';
import { authApi } from '../services/authApi';
import { LoginPage } from './LoginPage';

vi.mock('../services/authApi', () => ({
  authApi: {
    login: vi.fn(),
  },
}));

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
  });

  it('logs in user and redirects to home on valid credentials', async () => {
    vi.mocked(authApi.login).mockResolvedValue({ token: 'jwt-token' });

    render(
      <AuthProvider>
        <MemoryRouter initialEntries={['/login']}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/" element={<div>home-page</div>} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    fireEvent.change(screen.getByLabelText(/Nom d'utilisateur/i), {
      target: { value: 'john' },
    });
    fireEvent.change(screen.getByLabelText(/Mot de passe/i), {
      target: { value: 'secret123' },
    });
    fireEvent.click(screen.getByRole('button', { name: /Se connecter/i }));

    await waitFor(() => {
      expect(authApi.login).toHaveBeenCalledWith({ username: 'john', password: 'secret123' });
      expect(screen.getByText('home-page')).toBeInTheDocument();
    });

    expect(localStorage.getItem('token')).toBe('jwt-token');
  });

  it('shows validation error when fields are empty', async () => {
    render(
      <AuthProvider>
        <MemoryRouter initialEntries={['/login']}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    fireEvent.click(screen.getByRole('button', { name: /Se connecter/i }));

    expect(
      await screen.findByText('Veuillez saisir votre nom d utilisateur et votre mot de passe.'),
    ).toBeInTheDocument();
    expect(authApi.login).not.toHaveBeenCalled();
  });

  it('shows error message when backend rejects credentials', async () => {
    vi.mocked(authApi.login).mockRejectedValue(new Error('Invalid username or password'));

    render(
      <AuthProvider>
        <MemoryRouter initialEntries={['/login']}>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
          </Routes>
        </MemoryRouter>
      </AuthProvider>,
    );

    fireEvent.change(screen.getByLabelText(/Nom d'utilisateur/i), {
      target: { value: 'john' },
    });
    fireEvent.change(screen.getByLabelText(/Mot de passe/i), {
      target: { value: 'badpass' },
    });
    fireEvent.click(screen.getByRole('button', { name: /Se connecter/i }));

    expect(await screen.findByText('Invalid username or password')).toBeInTheDocument();
  });
});
