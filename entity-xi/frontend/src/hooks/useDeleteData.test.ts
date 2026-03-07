import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { dataApi } from '../services/dataApi';
import type { DeleteDataResponse } from '../types/types';
import { useDeleteData } from './useDeleteData';

vi.mock('../services/dataApi', () => ({
    dataApi: {
        deleteData: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('useDeleteData', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useDeleteData());
    
        expect(result.current.isDeleting).toBe(false);
        expect(result.current.errorDelete).toBeNull();
        expect(result.current.message).toBeNull();
    });
        
    it('deletes data successfully', async () => {
        const mockMessage: DeleteDataResponse = { message: 'Data deleted successfully' };
        
        vi.mocked(dataApi.deleteData).mockResolvedValue(mockMessage);
        const { result } = renderHook(() => useDeleteData());

        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.isDeleting).toBe(false);
        expect(result.current.errorDelete).toBeNull();
        expect(result.current.message).toBe(mockMessage.message);
    });

    it('handles API errors', async () => {
        vi.mocked(dataApi.deleteData).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useDeleteData());
        
        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.isDeleting).toBe(false);
        expect(result.current.errorDelete).toBe('API Error');
        expect(result.current.message).toBeNull();
    });
        
    it('handles unknown errors', async () => {
        vi.mocked(dataApi.deleteData).mockRejectedValue('Unknown error');

        const { result } = renderHook(() => useDeleteData());
        
        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.isDeleting).toBe(false);
        expect(result.current.errorDelete).toBe('An unknown error occurred');
        expect(result.current.message).toBeNull();
    });

    it('sets isDeleting to true while deleting', async () => {
        const mockMessage: DeleteDataResponse = { message: 'Data deleted successfully' };
        
        vi.mocked(dataApi.deleteData).mockImplementation(() => {
            return new Promise((resolve) => {
                setTimeout(() => resolve(mockMessage), 100);
            });
        });

        const { result } = renderHook(() => useDeleteData());

        act(() => {
            result.current.handleDeleteData('test-tag');
        });

        expect(result.current.isDeleting).toBe(true);

        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.isDeleting).toBe(false);
    });

    it('resets error and message state on new delete attempt', async () => {
        vi.mocked(dataApi.deleteData).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useDeleteData());
        
        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.errorDelete).toBe('API Error');
        expect(result.current.message).toBeNull();

        const mockMessage: DeleteDataResponse = { message: 'Data deleted successfully' };
        vi.mocked(dataApi.deleteData).mockResolvedValue(mockMessage);

        await act(async () => {
            await result.current.handleDeleteData('test-tag');
        });

        expect(result.current.errorDelete).toBeNull();
        expect(result.current.message).toBe(mockMessage.message);
    });
});
    