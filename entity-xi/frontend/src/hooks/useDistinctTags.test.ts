import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { dataApi } from '../services/dataApi';
import { useDistinctTags } from './useDistinctTags';

vi.mock('../services/dataApi', () => ({
    dataApi: {
        getDistinctTags: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('useDistinctTags', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useDistinctTags());
    
        expect(result.current.tags).toEqual([]);
        expect(result.current.isLoading).toBe(false);
        expect(result.current.error).toBeNull();
    });
        
    it('fetches distinct tags successfully', async () => {
        const mockTags = ['tag1', 'tag2', 'tag3'];
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(mockTags);
    
        const { result } = renderHook(() => useDistinctTags());

        await act(async () => {
            await result.current.fetchDistinctTags();
        });

        expect(result.current.tags).toEqual(mockTags);
        expect(result.current.isLoading).toBe(false);
        expect(result.current.error).toBeNull();
    });

    it('handles API errors', async () => {
        vi.mocked(dataApi.getDistinctTags).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useDistinctTags());
        
        await act(async () => {
            await result.current.fetchDistinctTags();
        });

        expect(result.current.tags).toEqual([]);
        expect(result.current.isLoading).toBe(false);
        expect(result.current.error).toBe('API Error');
    });
        
    it('handles unknown errors', async () => {
        vi.mocked(dataApi.getDistinctTags).mockRejectedValue('Unknown error');

        const { result } = renderHook(() => useDistinctTags());
        
        await act(async () => {
            await result.current.fetchDistinctTags();
        });

        expect(result.current.tags).toEqual([]);
        expect(result.current.isLoading).toBe(false);
        expect(result.current.error).toBe('An unknown error occurred');
    });
});