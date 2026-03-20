import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { authApi } from '../services/authApi';
import { AdminUserCreation } from './AdminUserCreation';

vi.mock('../services/authApi', () => ({
  authApi: {
    login: vi.fn(),
    register: vi.fn(),
  },
}));

describe('AdminUserCreation', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('creates a user successfully', async () => {
    vi.mocked(authApi.register).mockResolvedValue();

    render(<AdminUserCreation />);

    fireEvent.change(screen.getByLabelText('Username:'), { target: { value: 'new-user' } });
    fireEvent.change(screen.getByLabelText('Password:'), { target: { value: 'secret123' } });
    fireEvent.change(screen.getByLabelText('Confirm password:'), {
      target: { value: 'secret123' },
    });
    fireEvent.change(screen.getByLabelText('Role:'), { target: { value: 'ADMIN' } });
    fireEvent.click(screen.getByRole('button', { name: /Create user/i }));

    await waitFor(() => {
      expect(authApi.register).toHaveBeenCalledWith({
        username: 'new-user',
        password: 'secret123',
        role: 'ADMIN',
      });
    });

    expect(screen.getByText('User account created successfully.')).toBeInTheDocument();
  });

  it('shows validation error when passwords do not match', async () => {
    render(<AdminUserCreation />);

    fireEvent.change(screen.getByLabelText('Username:'), { target: { value: 'new-user' } });
    fireEvent.change(screen.getByLabelText('Password:'), { target: { value: 'secret123' } });
    fireEvent.change(screen.getByLabelText('Confirm password:'), {
      target: { value: 'different' },
    });
    fireEvent.click(screen.getByRole('button', { name: /Create user/i }));

    expect(await screen.findByText('Passwords do not match.')).toBeInTheDocument();
    expect(authApi.register).not.toHaveBeenCalled();
  });

  it('shows backend error when creation fails', async () => {
    vi.mocked(authApi.register).mockRejectedValue(new Error('Username already exists'));

    render(<AdminUserCreation />);

    fireEvent.change(screen.getByLabelText('Username:'), { target: { value: 'existing-user' } });
    fireEvent.change(screen.getByLabelText('Password:'), { target: { value: 'secret123' } });
    fireEvent.change(screen.getByLabelText('Confirm password:'), {
      target: { value: 'secret123' },
    });
    fireEvent.click(screen.getByRole('button', { name: /Create user/i }));

    expect(await screen.findByText('Username already exists')).toBeInTheDocument();
  });
});