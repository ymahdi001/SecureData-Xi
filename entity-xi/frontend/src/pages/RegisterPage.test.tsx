import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { useAuth } from '../hooks/useAuth';
import RegisterPage from './RegisterPage';

vi.mock('../hooks/useAuth', () => ({
    useAuth: vi.fn(),
}));

describe('Register', () => {
    beforeEach(() => {
        vi.clearAllMocks();
    });

    it('renders the registration form', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: null,
            isAuthenticated: false,
            isAdmin: false,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(<RegisterPage />);
        expect(screen.getByRole('heading', { name: 'Register' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Register' })).toBeInTheDocument();
    });
    
    it('calls register on form submission', async () => {
        const mockRegister = vi.fn().mockResolvedValue(undefined);
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: null,
            isAuthenticated: false,
            isAdmin: false,
            register: mockRegister,
            logout: vi.fn(),
        });

        render(<RegisterPage />);

        fireEvent.change(screen.getByPlaceholderText('Username'), { target: { value: 'testuser' } });
        fireEvent.change(screen.getByPlaceholderText('Password'), { target: { value: 'password123' } });
        fireEvent.change(screen.getByPlaceholderText('Confirm Password'), { target: { value: 'password123' } });
        fireEvent.click(screen.getByRole('button', { name: 'Register' }));

        await waitFor(() => {
            expect(mockRegister).toHaveBeenCalledWith({ username: 'testuser', password: 'password123', role: 'USER' });
        });
    });

    it('displays an error when passwords do not match', async () => {
        render(<RegisterPage />);

        fireEvent.change(screen.getByPlaceholderText('Username'), { target: { value: 'testuser' } });
        fireEvent.change(screen.getByPlaceholderText('Password'), { target: { value: 'password123' } });
        fireEvent.change(screen.getByPlaceholderText('Confirm Password'), { target: { value: 'password456' } });
        fireEvent.click(screen.getByRole('button', { name: 'Register' }));

        expect(await screen.findByText(/passwords do not match/i)).toBeInTheDocument();
    });
});