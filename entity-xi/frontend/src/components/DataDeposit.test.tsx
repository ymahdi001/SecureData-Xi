import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { dataApi } from '../services/dataApi';
import { parseFile } from '../services/parseFile';
import type { DepositDataRequest } from '../types/types';
import { DataDeposit } from './DataDeposit';

vi.mock('../services/dataApi', () => ({
    dataApi: {
        depositData: vi.fn(),
        getDistinctTags: vi.fn(),
    },
}));

vi.mock('../services/parseFile', () => ({
    parseFile: vi.fn(),
}));

beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(dataApi.getDistinctTags).mockResolvedValue([]);
    vi.mocked(parseFile).mockResolvedValue([{ key: 'value' }]);
});

describe('DataDeposit Component', () => {
    it('renders the component correctly', async () => {
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        expect(screen.getByText('Deposit Data')).toBeInTheDocument();
        expect(screen.getByLabelText('Upload File:')).toBeInTheDocument();
        expect(screen.getByLabelText('Tag:')).toBeInTheDocument();
        expect(screen.getByText('Deposit')).toBeInTheDocument();
    });

    it('handles file input change', async () => {
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['test content'], 'test.ndjson');

        fireEvent.change(fileInput, { target: { files: [file] } });
        expect(fileInput.files?.[0]).toBe(file);
    });

    it('handles file size validation', async () => {
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const largeFile = new File(['x'], 'large-file.ndjson');
        Object.defineProperty(largeFile, 'size', { value: 1.01 * 1024 * 1024 * 1024 });

        fireEvent.change(fileInput, { target: { files: [largeFile] } });
        
        await waitFor(() => {
            expect(screen.getByText('File size exceeds the maximum limit of 1 GB. Please select a smaller file.')).toBeInTheDocument();
        });
    });

    it('display loading state during deposit', async () => {
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue([]);
        vi.mocked(dataApi.depositData).mockImplementation(() => new Promise(() => { }));
        
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['{"key":"value"}'], 'test.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: 'test-tag' } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(screen.getByText('Depositing...')).toBeInTheDocument();
        });
        
        const submitButton = screen.getByRole('button', { name: /deposit/i });
        expect(submitButton).toBeDisabled();
    });

    it('handles successful data deposit', async () => {
        const depositData = { key: 'value' };
        const tag = 'test-tag';
        const depositRequest: DepositDataRequest = { listNonEncryptedData: [depositData], tag };
        const successMessage = 'Success: Data deposited successfully';
        vi.mocked(parseFile).mockResolvedValue([depositData]);
        vi.mocked(dataApi.depositData).mockResolvedValue();
        
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['{"key":"value"}'], 'test.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: tag } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(dataApi.depositData).toHaveBeenCalledWith(depositRequest);
            expect(screen.queryByText('Depositing...')).not.toBeInTheDocument();
            expect(fileInput.value).toBe('');
            expect(tagInput.value).toBe('');
        });

        expect(screen.getByText(successMessage)).toBeInTheDocument();
    });

    it('handles API errors during data deposit', async () => {
        const errorMessage = 'API error occurred';
        vi.mocked(dataApi.depositData).mockRejectedValue(new Error(errorMessage));
        
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['{"key":"value"}'], 'test.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: 'test-tag' } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(dataApi.depositData).toHaveBeenCalled();
            expect(screen.queryByText('Depositing...')).not.toBeInTheDocument();
            expect(fileInput.value).toBe('');
            expect(tagInput.value).toBe('');
        });

        expect(screen.getByText(`Error: ${errorMessage}`)).toBeInTheDocument();
    });

    it('handles empty file error', async () => {
        const errorMessage = 'Error: The file is empty or contains invalid data. Please provide a valid NDJSON file.';
        vi.mocked(parseFile).mockResolvedValue([]);

        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File([''], 'empty.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: 'test-tag' } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(screen.getByText(errorMessage)).toBeInTheDocument();
        });
    });

    it('handle error if no file when submiting', async () => {
        const errorMessage = 'Please select a file';
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: 'test-tag' } });
        
        const form = tagInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(screen.getByText(errorMessage)).toBeInTheDocument();
        });
    });

    it('handle error if no tag when submiting', async () => {
        const errorMessage = 'Please enter a tag';
        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['{"key":"value"}'], 'test.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(screen.getByText(errorMessage)).toBeInTheDocument();
        });
    });

    it('should not deposit data if tag already exists', async () => {
        const existingTag = 'existing-tag';
        const errorMessage = 'The tag already exists. Please choose a different tag.';
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue([existingTag]);

        render(<DataDeposit />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        
        const fileInput = screen.getByLabelText('Upload File:') as HTMLInputElement;
        const file = new File(['{"key":"value"}'], 'test.ndjson');
        fireEvent.change(fileInput, { target: { files: [file] } });

        const tagInput = screen.getByLabelText('Tag:') as HTMLInputElement;
        fireEvent.change(tagInput, { target: { value: existingTag } });

        const form = fileInput.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => {
            expect(screen.getByText(errorMessage)).toBeInTheDocument();
            expect(dataApi.depositData).not.toHaveBeenCalled();
        });
    });
});