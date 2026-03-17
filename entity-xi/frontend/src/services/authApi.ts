import type { LoginResponse, LoginRequest } from '../types/auth';
import type { ApiError } from '../types/types';

const API_URL = '/api';

export const authApi = {
  login: async (payload: LoginRequest): Promise<LoginResponse> => {
    const response = await fetch(`${API_URL}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    });

    if (!response.ok) {
      let message = 'Invalid username or password';
      try {
        const errorData = (await response.json()) as ApiError;
        message = errorData.message || message;
      } catch {
        // Keep default message when backend does not return JSON.
      }
      throw new Error(message);
    }

    return response.json() as Promise<LoginResponse>;
  },
};