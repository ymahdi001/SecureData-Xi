import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import { useAuth } from '../hooks/useAuth';
import Layout from './Layout';

vi.mock('../hooks/useAuth', () => ({
    useAuth: vi.fn(),
}));

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
    const actual = await vi.importActual('react-router-dom');
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});

const createTokenWithRoles = (roles: string | string[] | null): string => {
    const payload = {
        roles,
    };
    const base64Payload = btoa(JSON.stringify(payload)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
    return `header.${base64Payload}.signature`;
};

describe('Layout', () => {
    it('renders the header with correct basic information', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: 'mock-token',
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.getByText('Hub-R')).toBeInTheDocument();
        expect(screen.getByRole('button', { name: 'Search' })).toBeInTheDocument();
        expect(screen.queryByRole('button', { name: 'Logout' })).toBeInTheDocument();
        expect(screen.queryByRole('button', { name: 'Create Account' })).not.toBeInTheDocument();
    });
    
    it('renders the Create Account button for admin users', () => {
        const adminToken = createTokenWithRoles('ADMIN');
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: adminToken,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.getByRole('button', { name: 'Create Account' })).toBeInTheDocument();
    });

    it('does not render the Create Account button for non-admin users', () => {
        const userToken = createTokenWithRoles('USER');
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: userToken,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.queryByRole('button', { name: 'Create Account' })).not.toBeInTheDocument();
    });

    it('calls logout and navigates on Logout button click', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: 'mock-token',
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        fireEvent.click(screen.getByRole('button', { name: 'Logout' }));
        expect(useAuth().logout).toHaveBeenCalled();
        expect(mockNavigate).toHaveBeenCalledWith('/login');
    });

    it('shows outlet content', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: 'mock-token',
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter initialEntries={['/']}>
                <Routes>
                    <Route path="/" element={<Layout />}>
                        <Route index element={<div data-testid="home-content">Home Content</div>} />
                    </Route>
                </Routes>
            </MemoryRouter>
        );

        // Since Outlet is used, we can only check if it renders without crashing.
        expect(screen.getByText('Hub-R')).toBeInTheDocument();
        expect(screen.getByTestId('home-content')).toHaveTextContent('Home Content');
    });

    it('handles invalid token gracefully', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: null,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.queryByRole('button', { name: 'Create Account' })).not.toBeInTheDocument();
    });

    it('handles token with no roles', () => {
        const tokenWithNoRoles = createTokenWithRoles(null);
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: tokenWithNoRoles,
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.queryByRole('button', { name: 'Create Account' })).not.toBeInTheDocument();
    });

    it('handles error during token parsing gracefully', () => {
        vi.mocked(useAuth).mockReturnValue({
            login: vi.fn(),
            token: 'header.invalidbase64.signature',
            register: vi.fn(),
            logout: vi.fn(),
        });

        render(
            <MemoryRouter>
                <Layout/>
            </MemoryRouter>
        );

        expect(screen.queryByRole('button', { name: 'Create Account' })).not.toBeInTheDocument();
    });
});