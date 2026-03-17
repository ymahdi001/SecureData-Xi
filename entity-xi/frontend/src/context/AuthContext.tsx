import { useEffect, useMemo, useState, type ReactNode } from 'react';
import { authApi } from '../services/authApi';
import { AuthContext } from './authContext';

interface AuthProviderProps {
  children: ReactNode;
}

const decodeBase64Url = (value: string) => {
  const normalized = value.replace(/-/g, '+').replace(/_/g, '/');
  const padding = '='.repeat((4 - (normalized.length % 4)) % 4);
  return atob(normalized + padding);
};

const extractRolesFromToken = (token: string | null): string[] => {
  if (!token) {
    return [];
  }

  try {
    const [, payload] = token.split('.');
    if (!payload) {
      return [];
    }

    const parsedPayload = JSON.parse(decodeBase64Url(payload)) as { roles?: unknown };
    return Array.isArray(parsedPayload.roles)
      ? parsedPayload.roles.filter((role): role is string => typeof role === 'string')
      : [];
  } catch {
    return [];
  }
};

export const AuthProvider = ({ children }: AuthProviderProps) => {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'));

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
  };

  const login = async (username: string, password: string) => {
    const result = await authApi.login({ username, password });
    localStorage.setItem('token', result.token);
    setToken(result.token);
  };

  useEffect(() => {
    const onUnauthorized = () => logout();
    window.addEventListener('auth:unauthorized', onUnauthorized);
    return () => window.removeEventListener('auth:unauthorized', onUnauthorized);
  }, []);

  const value = useMemo(
    () => ({
      token,
      isAuthenticated: Boolean(token),
      isAdmin: extractRolesFromToken(token).includes('ADMIN'),
      login,
      logout,
    }),
    [token],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};