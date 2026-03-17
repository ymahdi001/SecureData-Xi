import { beforeEach, describe, expect, it, vi } from 'vitest';
import { authApi } from './authApi';

describe('authApi', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('returns token when credentials are valid', async () => {
    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: vi.fn().mockResolvedValue({ token: 'jwt-token' }),
    } as unknown as Response);

    const response = await authApi.login({ username: 'john', password: 'secret123' });

    expect(fetchSpy).toHaveBeenCalledWith('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'john', password: 'secret123' }),
    });
    expect(response).toEqual({ token: 'jwt-token' });
  });

  it('throws backend message when credentials are invalid', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      json: vi.fn().mockResolvedValue({ message: 'Invalid username or password' }),
    } as unknown as Response);

    await expect(authApi.login({ username: 'john', password: 'wrong' })).rejects.toThrow(
      'Invalid username or password',
    );
  });

  it('falls back to default message when error payload is not JSON', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      json: vi.fn().mockRejectedValue(new Error('Bad JSON')),
    } as unknown as Response);

    await expect(authApi.login({ username: 'john', password: 'wrong' })).rejects.toThrow(
      'Invalid username or password',
    );
  });

  it('registers a user with authenticated request', async () => {
    localStorage.setItem('token', 'admin-token');
    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: vi.fn(),
    } as unknown as Response);

    await authApi.register({ username: 'new-user', password: 'secret123', role: 'USER' });

    expect(fetchSpy).toHaveBeenCalledWith('/api/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: 'Bearer admin-token',
      },
      body: JSON.stringify({ username: 'new-user', password: 'secret123', role: 'USER' }),
    });
  });
});
