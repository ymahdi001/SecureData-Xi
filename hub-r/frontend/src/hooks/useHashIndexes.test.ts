import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { searchApi } from '../services/searchApi';
import { useHashIndexes } from './useHashIndexes';

vi.mock('../services/searchApi', () => ({
    searchApi: {
        getHashIndexes: vi.fn(),
        getHashIndexLabels: vi.fn(),
        getHashIndexGroups: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('useHashIndexes', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useHashIndexes());
    
        expect(result.current.hashIndexes).toEqual([]);
        expect(result.current.hashIndexLabels).toEqual([]);
        expect(result.current.hashIndexGroups).toEqual([]);
        expect(result.current.error).toBeNull();
    });
        
    it('retrieves hash indexes successfully', async () => {
        const mockData = ['index1', 'index2', 'index3'];
        const mockLabels = ['Index 1', 'Index 2', 'Index 3'];
        const mockGroups = [['index1', 'index2'], ['index3']];
        
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(mockData);
        vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue(mockLabels);
        vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue(mockGroups);

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.hashIndexes).toEqual(mockData);
        expect(result.current.hashIndexLabels).toEqual(mockLabels);
        expect(result.current.hashIndexGroups).toEqual(mockGroups);
        expect(result.current.error).toBeNull();
    });

    it('handles API errors', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue(new Error('API Error'));
        vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue([]);
        vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue([]);

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('API Error');
        expect(result.current.hashIndexes).toEqual([]);
        expect(result.current.hashIndexLabels).toEqual([]);
        expect(result.current.hashIndexGroups).toEqual([]);
    });
        
    it('handles unknown errors', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue('Unknown error');
        vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue([]);
        vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue([]);

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('An unknown error occurred');
        expect(result.current.hashIndexes).toEqual([]);
        expect(result.current.hashIndexLabels).toEqual([]);
        expect(result.current.hashIndexGroups).toEqual([]);
    });
        
    it('resets error state on successful fetch after an error', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue(new Error('API Error'));
        vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue([]);
        vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue([]);

        const { result } = renderHook(() => useHashIndexes());

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.error).toBe('API Error');

        const mockData = ['index1', 'index2'];
        const mockLabels = ['Index 1', 'Index 2'];
        const mockGroups = [['index1', 'index2']];
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(mockData);
        vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue(mockLabels);
        vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue(mockGroups);

        await act(async () => {
        await result.current.fetchHashIndexes();
        });

        expect(result.current.hashIndexes).toEqual(mockData);
        expect(result.current.hashIndexLabels).toEqual(mockLabels);
        expect(result.current.hashIndexGroups).toEqual(mockGroups);
        expect(result.current.error).toBeNull();
    });      
});