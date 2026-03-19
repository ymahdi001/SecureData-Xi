import { useState, type FormEvent } from 'react';
import { authApi } from '../services/authApi';
import '../styles/adminUserCreationStyle.css';

export const AdminUserCreation = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [role, setRole] = useState<'USER' | 'ADMIN'>('USER');
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setSuccessMessage(null);

    if (!username.trim() || !password.trim()) {
      setError('Please enter a username and password.');
      return;
    }

    if (password.length < 6) {
      setError('Password must contain at least 6 characters.');
      return;
    }

    if (password !== confirmPassword) {
      setError('Passwords do not match.');
      return;
    }

    setIsSubmitting(true);
    try {
      await authApi.register({ username: username.trim(), password, role });
      setSuccessMessage('User account created successfully.');
      setUsername('');
      setPassword('');
      setConfirmPassword('');
      setRole('USER');
    } catch (submissionError: unknown) {
      setError(
        submissionError instanceof Error ? submissionError.message : 'Failed to create user.',
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="container">
      <h2>Create User</h2>
      {error && <div className="error">{error}</div>}
      {successMessage && <div className="success">{successMessage}</div>}

      <div className="admin-user-form">
        <form onSubmit={handleSubmit}>
          <div className="admin-user-field">
            <label htmlFor="new-username">Username:</label>
            <input
              id="new-username"
              type="text"
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div className="admin-user-field">
            <label htmlFor="new-password">Password:</label>
            <input
              id="new-password"
              type="password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div className="admin-user-field">
            <label htmlFor="confirm-password">Confirm password:</label>
            <input
              id="confirm-password"
              type="password"
              value={confirmPassword}
              onChange={(event) => setConfirmPassword(event.target.value)}
              disabled={isSubmitting}
            />
          </div>

          <div className="admin-user-field">
            <label htmlFor="new-user-role">Role:</label>
            <div className="role-select-wrapper">
              <select
                id="new-user-role"
                className="role-select"
                value={role}
                onChange={(event) => setRole(event.target.value as 'USER' | 'ADMIN')}
                disabled={isSubmitting}
              >
                <option value="USER">User</option>
                <option value="ADMIN">Admin</option>
              </select>
              <span className={`role-badge ${role === 'ADMIN' ? 'admin' : 'user'}`}>{role}</span>
            </div>
          </div>

          <p className="role-helper-text">
            {role === 'ADMIN'
              ? 'Admin can create other accounts and manage protected actions.'
              : 'User can access standard Xi data operations.'}
          </p>

          <button type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Creating user...' : 'Create user'}
          </button>
        </form>
      </div>
    </div>
  );
};