import type { CreateUserRequest, LoginResponse, LoginRequest } from '../types/auth';
import type { ApiError } from '../types/types';
import { api } from './api';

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

    register: async (payload: CreateUserRequest): Promise<void> => {
    const token = localStorage.getItem('token');
    if (!token) {
      throw new Error('Unauthorized');
    }

    const response = await fetch(`${API_URL}/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify(payload),
    });

    if (!response.ok) {
      let message = 'Failed to register user';
      try {
        const errorData = (await response.json()) as ApiError;
        message = errorData.message || message;
      } catch {
        // Keep default message when backend does not return JSON.
      }
      throw new Error(message);
    }
  },
};