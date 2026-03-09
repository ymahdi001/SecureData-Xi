import { act, renderHook } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { dataApi } from '../services/dataApi';
import { parseFile } from '../services/parseFile';
import { useDepositData } from './useDepositData';

vi.mock('../services/dataApi', () => ({
    dataApi: {
        depositData: vi.fn(),
    },
}));

vi.mock('../services/parseFile', () => ({
    parseFile: vi.fn(),
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('useDepositData', () => {
    it('should have correct initial state', () => {
        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));
    
        expect(result.current.isDepositing).toBe(false);
        expect(result.current.error).toBeNull();
        expect(result.current.message).toBeNull();
    });
        
    it('file should not be empty', async () => {
        const mockMessage = "The file is empty or contains invalid data. Please provide a valid NDJSON file.";
        vi.mocked(parseFile).mockResolvedValue([]);
    
        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));

        await act(async () => {
            await result.current.handleDepositData(new File([], 'test.ndjson'), 'test-tag');
        });

        expect(result.current.isDepositing).toBe(false);
        expect(result.current.error).toBe(mockMessage);
        expect(result.current.message).toBeNull();
    });

    it('deposits data successfully', async () => {
        vi.mocked(parseFile).mockResolvedValue([{ key: 'value' }]);
        vi.mocked(dataApi.depositData).mockResolvedValue();

        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));

        await act(async () => {
            await result.current.handleDepositData(new File(['{"key":"value"}'], 'test.ndjson'), 'test-tag');
        });

        expect(result.current.isDepositing).toBe(false);
        expect(result.current.error).toBeNull();
        expect(result.current.message).toBe('Data deposited successfully');
    });

    it('handles API errors', async () => {
        vi.mocked(parseFile).mockResolvedValue([{ key: 'value' }]);
        vi.mocked(dataApi.depositData).mockRejectedValue(new Error('API Error'));

        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));
        
        await act(async () => {
            await result.current.handleDepositData(new File(['{"key":"value"}'], 'test.ndjson'), 'test-tag');
        });

        expect(result.current.isDepositing).toBe(false);
        expect(result.current.error).toBe('API Error');
        expect(result.current.message).toBeNull();
    });

    it('handles unknown errors', async () => {
        vi.mocked(parseFile).mockResolvedValue([{ key: 'value' }]);
        vi.mocked(dataApi.depositData).mockRejectedValue('Unknown error');

        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));
        
        await act(async () => {
            await result.current.handleDepositData(new File(['{"key":"value"}'], 'test.ndjson'), 'test-tag');
        });

        expect(result.current.isDepositing).toBe(false);
        expect(result.current.error).toBe('An unknown error occurred');
        expect(result.current.message).toBeNull();
    });

    it('should call depositData multiple times for large files', async () => {
        const largeData = Array.from({ length: 12000 }, (_, i) => ({ key: `value${i}` }));
        vi.mocked(parseFile).mockResolvedValue(largeData);
        vi.mocked(dataApi.depositData).mockResolvedValue();

        const { result } = renderHook(() => useDepositData({ setFile: vi.fn() }));

        await act(async () => {
            await result.current.handleDepositData(new File([JSON.stringify(largeData)], 'test.ndjson'), 'test-tag');
        });
        
        expect(dataApi.depositData).toHaveBeenCalledTimes(3);
        expect(dataApi.depositData).toHaveBeenNthCalledWith(1, { listNonEncryptedData: largeData.slice(0, 5000), tag: 'test-tag' });
        expect(dataApi.depositData).toHaveBeenNthCalledWith(2, { listNonEncryptedData: largeData.slice(5000, 10000), tag: 'test-tag' });
        expect(dataApi.depositData).toHaveBeenNthCalledWith(3, { listNonEncryptedData: largeData.slice(10000), tag: 'test-tag' });
    });
});