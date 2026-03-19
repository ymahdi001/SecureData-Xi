import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { useAuth } from '../hooks/useAuth';
import LoginPage from './LoginPage';

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
    const actual = await vi.importActual('react-router-dom');
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

vi.mock('../hooks/useAuth', () => ({
    useAuth: vi.fn(),
}));

describe('Login', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('renders the login form', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: null,
            isAuthenticated: false,
            isAdmin: false,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );
        expect(screen.getByRole('heading', { name: 'Entity-XI' })).toBeInTheDocument();
        expect(screen.getByRole('heading', { name: 'Login' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Login' })).toBeInTheDocument();
    });

    it('calls login and navigates on form submission', async () => {
        const mockLogin = vi.fn().mockResolvedValue(undefined);
        vi.mocked(useAuth).mockReturnValue({
            login: mockLogin,
            token: null,
            isAuthenticated: false,
            isAdmin: false,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );

        fireEvent.change(screen.getByPlaceholderText('Username'), { target: { value: 'testuser' } });
        fireEvent.change(screen.getByPlaceholderText('Password'), { target: { value: 'password123' } });
        fireEvent.click(screen.getByRole('button', { name: 'Login' }));

        expect(mockLogin).toHaveBeenCalledWith({ username: 'testuser', password: 'password123' });
        await waitFor(() => {
            expect(mockLogin).toHaveBeenCalledTimes(1);
            expect(mockLogin).toHaveBeenCalledWith({ username: 'testuser', password: 'password123' });
            expect(mockNavigate).toHaveBeenCalledTimes(1);
            expect(mockNavigate).toHaveBeenCalledWith('/');
        });
    });

    it('should not navigate if login fails', async () => {
        const mockLogin = vi.fn().mockRejectedValue(new Error('Login failed'));
        vi.mocked(useAuth).mockReturnValue({
            login: mockLogin,
            token: null,
            isAuthenticated: false,
            isAdmin: false,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <LoginPage />
            </MemoryRouter>
        );

        fireEvent.change(screen.getByPlaceholderText('Username'), { target: { value: 'testuser' } });
        fireEvent.change(screen.getByPlaceholderText('Password'), { target: { value: 'password123' } });
        fireEvent.click(screen.getByRole('button', { name: 'Login' }));

        expect(mockLogin).toHaveBeenCalledWith({ username: 'testuser', password: 'password123' });
        await waitFor(() => {
            expect(mockLogin).toHaveBeenCalledTimes(1);
            expect(mockNavigate).not.toHaveBeenCalled();
        });
    });
});
        