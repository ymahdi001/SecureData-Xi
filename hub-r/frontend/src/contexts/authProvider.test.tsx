import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { useContext } from 'react';
import { afterAll, beforeEach, describe, expect, it, vi } from 'vitest';
import { AuthContext } from '../contexts/authContext';
import { AuthProvider } from '../contexts/authProvider';
import { authApi } from '../services/authApi';

vi.mock('../services/authApi', () => ({
  authApi: {
    login: vi.fn(),
    register: vi.fn(),
  },
}));

const TestComponent = () => {
    const auth = useContext(AuthContext);

    const handleLogin = async () => {
        try {
            await auth?.login({ username: 'test', password: 'test' });
        } catch { 
            // ignore
        }
    };

    const handleRegister = async () => {
        try {
            await auth?.register({ username: 'test', password: 'test' });
        } catch {
            // ignore
        }
    };
    return (
        <div>
            <button onClick={handleLogin}>Login</button>
            <button onClick={handleRegister}>Register</button>
            <button onClick={() => auth?.logout()}>Logout</button>
            <div data-testid="token">{auth?.token}</div>
        </div>
    );
}

describe('AuthProvider', () => {
    beforeEach(() => {
        sessionStorage.clear();
        vi.clearAllMocks();
    });

    afterAll(() => {
        sessionStorage.clear();
    });

    it('should login and store token', async () => {
        const mockToken = 'mock-token';
        vi.mocked(authApi.login).mockResolvedValue({ token: mockToken });

        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        fireEvent.click(screen.getByText('Login'));
        await waitFor(() => expect(screen.getByTestId('token').textContent).toBe(mockToken));
        expect(sessionStorage.getItem('token')).toBe(mockToken);
        expect(authApi.login).toHaveBeenCalledWith({ username: 'test', password: 'test' });
    });
    
    it('should register successfully', async () => {
        vi.mocked(authApi.register).mockResolvedValue(undefined);

        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        fireEvent.click(screen.getByText('Register'));
        await waitFor(() => expect(authApi.register).toHaveBeenCalledWith({ username: 'test', password: 'test' }));
    });

    it('should logout and clear token', async () => {
        sessionStorage.setItem('token', 'mock-token');

        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        fireEvent.click(screen.getByText('Logout'));
        await waitFor(() => expect(screen.getByTestId('token').textContent).toBe(''));
        expect(sessionStorage.getItem('token')).toBeNull();
    });

    it('should initialize with token from sessionStorage', () => {
        const mockToken = 'mock-token';
        sessionStorage.setItem('token', mockToken);

        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        expect(screen.getByTestId('token').textContent).toBe(mockToken);
    });

    it('should handle login error', async () => {
        const errorMessage = 'Login failed';
        vi.mocked(authApi.login).mockRejectedValue(new Error(errorMessage));
        const spy = vi.spyOn(console, 'error').mockImplementation(() => {});

        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        fireEvent.click(screen.getByText('Login'));
        await waitFor(() => expect(screen.getByTestId('token').textContent).toBe(''));
        expect(sessionStorage.getItem('token')).toBeNull();

        spy.mockRestore();
    });

    it('sessionStorage should persist token across reloads', () => {
        const mockToken = 'mock-token';
        sessionStorage.setItem('token', mockToken);

        const { unmount } = render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        expect(screen.getByTestId('token').textContent).toBe(mockToken);

        unmount();

        // Simulate page reload by re-rendering the component
        render(
            <AuthProvider>
                <TestComponent />
            </AuthProvider>
        );

        expect(screen.getByTestId('token').textContent).toBe(mockToken);
    });

    it('should not set token if API response is invalid', async () => {
        vi.mocked(authApi.login).mockResolvedValue({} as { token: string });

        render(<AuthProvider><TestComponent /></AuthProvider>);
        
        fireEvent.click(screen.getByText('Login'));

        await waitFor(() => {
            expect(screen.getByTestId('token').textContent).not.toBe('undefined');
        });
    });
});
        