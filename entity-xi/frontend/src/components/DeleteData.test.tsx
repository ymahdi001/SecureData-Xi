import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { dataApi } from '../services/dataApi';
import type { DeleteDataResponse } from '../types/types';
import { DeleteData } from './DeleteData';

vi.mock('../services/dataApi', () => ({
    dataApi: {
        deleteData: vi.fn(),
        getDistinctTags: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
});

describe('DeleteData Component', () => {
    it('renders the component correctly', async () => {
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(['tag1', 'tag2']);
        
        render(<DeleteData />);
        
        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });
        expect(screen.getByText('Delete Data')).toBeInTheDocument();
        expect(screen.getByLabelText('Select a tag to delete:')).toBeInTheDocument();
        expect(screen.getByText('Delete')).toBeInTheDocument();
    });

    it('handles tag selection and deletion', async () => {
        const deleteResponse: DeleteDataResponse = { message: 'Data deleted successfully' };
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(['tag1', 'tag2']);
        vi.mocked(dataApi.deleteData).mockResolvedValue(deleteResponse);
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });

        const select = screen.getByLabelText('Select a tag to delete:') as HTMLSelectElement;
        fireEvent.change(select, { target: { value: 'tag1' } });
        expect(select.value).toBe('tag1');

        const form = select.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => { 
            expect(dataApi.deleteData).toHaveBeenCalledWith('tag1');
            expect(screen.getByText('Data deleted successfully')).toBeInTheDocument();
        });
    });

    it('handles API errors during deletion', async () => {
        const errorMessage = 'API error occurred';
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(['tag1']);
        vi.mocked(dataApi.deleteData).mockRejectedValue(new Error(errorMessage));
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });

        const select = screen.getByLabelText('Select a tag to delete:') as HTMLSelectElement;
        fireEvent.change(select, { target: { value: 'tag1' } });

        const form = select.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => { 
            expect(dataApi.deleteData).toHaveBeenCalledWith('tag1');
            expect(screen.getByText(`Error deleting data: ${errorMessage}`)).toBeInTheDocument();
        });
    });

    it('displays message when no tags are available', async () => {
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue([]);
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });

        expect(screen.getByText('No tags available for deletion.')).toBeInTheDocument();
    });

    it('displays loading state while fetching tags', async () => {
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(['tag1', 'tag2']);
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
            expect(screen.getByText('Loading tags...')).toBeInTheDocument();
        });

    });

    it('updates the tag list after deletion', async () => {
        const deleteResponse: DeleteDataResponse = { message: 'Data deleted successfully' };
        vi.mocked(dataApi.getDistinctTags).mockResolvedValueOnce(['tag1', 'tag2']).mockResolvedValueOnce(['tag2']);
        vi.mocked(dataApi.deleteData).mockResolvedValue(deleteResponse);
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });

        const select = screen.getByLabelText('Select a tag to delete:') as HTMLSelectElement;
        fireEvent.change(select, { target: { value: 'tag1' } });

        const form = select.closest('form')!;
        fireEvent.submit(form);

        await waitFor(() => { 
            expect(dataApi.deleteData).toHaveBeenCalledWith('tag1');
            expect(screen.getByText('Data deleted successfully')).toBeInTheDocument();
            expect(screen.queryByText('tag1')).not.toBeInTheDocument();
            expect(screen.getByText('tag2')).toBeInTheDocument();
        });
    });

    it('should not submit the form if no tag is selected', async () => {
        vi.mocked(dataApi.getDistinctTags).mockResolvedValue(['tag1']);
        
        render(<DeleteData />);

        await waitFor(() => {
            expect(dataApi.getDistinctTags).toHaveBeenCalled();
        });

        const select = screen.getByLabelText('Select a tag to delete:') as HTMLSelectElement;
        const form = select.closest('form')!;
        fireEvent.submit(form);
        
        await waitFor(() => {
            expect(dataApi.deleteData).not.toHaveBeenCalled();
            expect(screen.getByText('Please select a tag to delete')).toBeInTheDocument();
        });
    });
});
