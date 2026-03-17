import { beforeEach, describe, expect, it, vi } from 'vitest';
import { api } from './api';

describe('api service', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    localStorage.clear();
  });

  it('removes token and dispatches unauthorized event on 401', async () => {
    const onUnauthorized = vi.fn();
    window.addEventListener('auth:unauthorized', onUnauthorized);
    localStorage.setItem('token', 'expired-token');

    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      json: vi.fn().mockResolvedValue({ message: 'Token has expired' }),
    } as unknown as Response);

    const apiClient = api();
    await expect(apiClient.get('/tags')).rejects.toThrow('Token has expired');

    expect(localStorage.getItem('token')).toBeNull();
    expect(onUnauthorized).toHaveBeenCalledTimes(1);

    window.removeEventListener('auth:unauthorized', onUnauthorized);
  });

  it('adds authorization header when token exists', async () => {
    localStorage.setItem('token', 'jwt-token');

    const fetchSpy = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      json: vi.fn().mockResolvedValue([]),
    } as unknown as Response);

    const apiClient = api();
    await apiClient.get('/tags');

    expect(fetchSpy).toHaveBeenCalledWith('/api/tags', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        Authorization: 'Bearer jwt-token',
      },
    });
  });
});
