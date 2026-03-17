import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import AuthForm from './AuthForm';

vi.mock('../services/authApi', () => ({
    authApi: {
        login: vi.fn(),
        register: vi.fn(),
    },
}));

describe('AuthForm', () => {
    it('renders the form with the correct title and button text', () => {
        render(
            <AuthForm
                title="Login"
                buttonText="Login"
                onSubmit={vi.fn()}
            />
        );
        expect(screen.getByRole('heading', { name: 'Login' })).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Login' })).toBeInTheDocument();
    });
    
    it('renders the confirm password field when isRegister is true', () => {
        render(
            <AuthForm
                title="Register"
                buttonText="Register"
                isRegister={true}
                onSubmit={vi.fn()}
            />
        );
        expect(screen.getByPlaceholderText('Confirm Password')).toBeInTheDocument();
    });

    it('does not render the confirm password field when isRegister is false', () => {
        render(
            <AuthForm
                title="Login"
                buttonText="Login"
                isRegister={false}
                onSubmit={vi.fn()}
            />
        );
        expect(screen.queryByPlaceholderText('Confirm Password')).not.toBeInTheDocument();
    });

    it('displays an error when passwords do not match during registration', async () => {
        render(
            <AuthForm
                title="Register"
                buttonText="Register"
                isRegister={true}
                onSubmit={vi.fn()}
            />
        );

        const usernameInput = screen.getByPlaceholderText('Username');
        const passwordInput = screen.getByPlaceholderText('Password');
        const confirmPasswordInput = screen.getByPlaceholderText('Confirm Password');
        const submitButton = screen.getByRole('button', { name: /register/i });

        fireEvent.change(usernameInput, { target: { value: 'testuser' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });
        fireEvent.change(confirmPasswordInput, { target: { value: 'password456' } });
        fireEvent.click(submitButton);

        expect(await screen.findByText(/passwords do not match/i)).toBeInTheDocument();
    });

    it('calls onSubmit with the correct credentials', async () => {
        const mockOnSubmit = vi.fn().mockResolvedValue(undefined);
        render(
            <AuthForm
                title="Login"
                buttonText="Login"
                onSubmit={mockOnSubmit}
            />
        );
        
        const usernameInput = screen.getByPlaceholderText('Username');
        const passwordInput = screen.getByPlaceholderText('Password');
        const submitButton = screen.getByRole('button', { name: /login/i });

        fireEvent.change(usernameInput, { target: { value: 'testuser' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });
        fireEvent.click(submitButton);

        await screen.findByText(/authentication successful/i);
        expect(mockOnSubmit).toHaveBeenCalledWith({ username: 'testuser', password: 'password123' });
        expect(usernameInput).toHaveValue('');
        expect(passwordInput).toHaveValue('');
    });

    it('displays an error message when onSubmit throws an error', async () => {
        const errorMessage = 'Login failed';
        const mockOnSubmit = vi.fn().mockRejectedValue(new Error(errorMessage));
        render(
            <AuthForm
                title="Login"
                buttonText="Login"
                onSubmit={mockOnSubmit}
            />
        );
        
        const usernameInput = screen.getByPlaceholderText('Username');
        const passwordInput = screen.getByPlaceholderText('Password');
        const submitButton = screen.getByRole('button', { name: /login/i });

        fireEvent.change(usernameInput, { target: { value: 'testuser' } });
        fireEvent.change(passwordInput, { target: { value: 'password123' } });
        fireEvent.click(submitButton);

        expect(await screen.findByText(errorMessage)).toBeInTheDocument();
        expect(usernameInput).toHaveValue('');
        expect(passwordInput).toHaveValue('');
    });
});