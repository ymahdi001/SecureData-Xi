import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { searchApi } from '../services/searchApi';
import { useHashIndexes } from './useHashIndexes';

vi.mock('../services/searchApi', () => ({
    searchApi: {
        getHashIndexes: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('useHashIndexes', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useHashIndexes());
    
        expect(result.current.hashIndexes).toEqual([]);
        expect(result.current.error).toBeNull();
    });
        
    it('retrieves hash indexes successfully', async () => {
        const mockData = ['index1', 'index2', 'index3'];
        
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(mockData);

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.hashIndexes).toEqual(mockData);
        expect(result.current.error).toBeNull();
    });

    it('handles API errors', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('API Error');
        expect(result.current.hashIndexes).toEqual([]);
    });
        
    it('handles unknown errors', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue('Unknown error');

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('An unknown error occurred');
        expect(result.current.hashIndexes).toEqual([]);
    });
        
    it('resets error state on successful fetch after an error', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('API Error');

        const mockData = ['index1', 'index2'];
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(mockData);

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.hashIndexes).toEqual(mockData);
        expect(result.current.error).toBeNull();
    });      
});