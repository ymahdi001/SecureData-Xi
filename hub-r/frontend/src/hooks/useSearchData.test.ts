import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { searchApi } from '../services/searchApi';
import type { SearchRequest, SearchResponse } from '../types/types';
import { useSearchData } from './useSearchData';

vi.mock('../services/searchApi', () => ({
    searchApi: {
        searchData: vi.fn(),
    },
}));

beforeEach(() => {
  vi.clearAllMocks();
});
    
describe('useSearchData', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useSearchData());

        expect(result.current.searchResults).toEqual([]);
        expect(result.current.error).toBeNull();
        expect(result.current.isLoading).toBe(false);
    });
    
    it('retrieves search results successfully', async () => {
        const mockData: SearchResponse = [
            {
                origin: "Entity test",
                tag: 'test-tag',
                payloadJson: "{ key1: 'value1', key2: 'value2' }",
            },
        ];
        
        vi.mocked(searchApi.searchData).mockResolvedValue(mockData);

        const { result } = renderHook(() => useSearchData());

        await act(async () => {
            await result.current.fetchSearchResults({ key: 'value' } as SearchRequest);
        });

        expect(result.current.searchResults).toEqual(mockData);
        expect(result.current.error).toBeNull();
        expect(result.current.isLoading).toBe(false);
    });

    it('handles API errors', async () => {
        vi.mocked(searchApi.searchData).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useSearchData());

        await act(async () => {
            await result.current.fetchSearchResults({ key: 'value' } as SearchRequest);
        });

        expect(result.current.error).toBe('API Error');
        expect(result.current.searchResults).toEqual([]);
        expect(result.current.isLoading).toBe(false);
    });
    
    it('handles unknown errors', async () => {
        vi.mocked(searchApi.searchData).mockRejectedValue('Unknown error');

        const { result } = renderHook(() => useSearchData());

        await act(async () => {
            await result.current.fetchSearchResults({ key: 'value' } as SearchRequest);
        });

        expect(result.current.error).toBe('An unknown error occurred');
        expect(result.current.searchResults).toEqual([]);
        expect(result.current.isLoading).toBe(false);
    });

    it('should filter out empty query attributes', async () => {
        const { result } = renderHook(() => useSearchData());

        await act(async () => {
            await result.current.fetchSearchResults({ key1: 'value1', key2: '', key3: null, key4: undefined } as unknown as SearchRequest);
        });

        expect(searchApi.searchData).toHaveBeenCalledWith({ key1: 'value1' });
    });
});