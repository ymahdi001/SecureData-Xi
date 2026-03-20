import { renderHook, waitFor } from '@testing-library/react';
import { act, type ReactNode } from 'react';
import { describe, expect, it, vi } from 'vitest';
import { AuthProvider } from '../contexts/authProvider';
import { authApi } from '../services/authApi';
import { useAuth } from './useAuth';

vi.mock('../services/authApi', () => ({
    authApi: {
        login: vi.fn(),
        register: vi.fn(),
    },
}));

describe('useAuth', () => {
    it('should throw an error if used outside of AuthProvider', () => {
        const spy = vi.spyOn(console, 'error').mockImplementation(() => {});
        expect(() => renderHook(() => useAuth())).toThrow("useAuth must be used within an AuthProvider");
        spy.mockRestore();
    });

    it('should return the auth context when used within AuthProvider', () => {
        const wrapper = ({ children }: { children: ReactNode }) => (<AuthProvider>{children}</AuthProvider>);
        const { result } = renderHook(() => useAuth(), { wrapper });
        expect(result.current).toHaveProperty('token');
        expect(result.current).toHaveProperty('login');
        expect(result.current).toHaveProperty('register');
        expect(result.current).toHaveProperty('logout');
    });

    it('should return null token when not logged in', () => {
        const wrapper = ({ children }: { children: ReactNode }) => (<AuthProvider>{children}</AuthProvider>);
        const { result } = renderHook(() => useAuth(), { wrapper });
        expect(result.current.token).toBeNull();
    });

    it('should update token on login', async () => {
        const mockToken = 'mock-token';
        vi.mocked(authApi.login).mockResolvedValue({ token: mockToken });
        const wrapper = ({ children }: { children: ReactNode }) => (<AuthProvider>{children}</AuthProvider>);
        const { result } = renderHook(() => useAuth(), { wrapper });
        await act(() => result.current.login({ username: 'test', password: 'test' }));
        await waitFor(() => {
            expect(result.current.token).toBe(mockToken);
        });
    });
});