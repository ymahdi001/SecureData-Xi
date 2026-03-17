import { render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it } from 'vitest';
import { AuthProvider } from './AuthContext';
import { useAuth } from '../hooks/useAuth';

const encodeBase64Url = (value: string) =>
  btoa(value).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/g, '');

const createTokenWithRoles = (roles: string[]) => {
  const header = encodeBase64Url(JSON.stringify({ alg: 'none', typ: 'JWT' }));
  const payload = encodeBase64Url(JSON.stringify({ roles }));
  return `${header}.${payload}.signature`;
};

const AuthProbe = () => {
  const { isAdmin } = useAuth();
  return <div>{isAdmin ? 'admin-user' : 'standard-user'}</div>;
};

describe('AuthProvider', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('exposes admin role when token contains ADMIN claim', () => {
    localStorage.setItem('token', createTokenWithRoles(['ADMIN']));

    render(
      <AuthProvider>
        <AuthProbe />
      </AuthProvider>,
    );

    expect(screen.getByText('admin-user')).toBeInTheDocument();
  });

  it('treats user as non-admin when token has no ADMIN role', () => {
    localStorage.setItem('token', createTokenWithRoles(['USER']));

    render(
      <AuthProvider>
        <AuthProbe />
      </AuthProvider>,
    );

    expect(screen.getByText('standard-user')).toBeInTheDocument();
  });
});