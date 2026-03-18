import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { searchApi } from '../services/searchApi';
import type { SearchResponse } from '../types/types';
import SearchForm from './SearchForm';

vi.mock('../services/searchApi', () => ({
    searchApi: {
        searchData: vi.fn(),
        getHashIndexes: vi.fn(),
        getHashIndexLabels: vi.fn(),
        getHashIndexGroups: vi.fn(),
    },
}));

beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(searchApi.getHashIndexLabels).mockResolvedValue([]);
    vi.mocked(searchApi.getHashIndexGroups).mockResolvedValue([]);
});

describe('SearchForm Component', () => {
    it('renders search inputs based on hash indexes', async () => {
        const mockHashIndexes = ['index1', 'index2'];
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(mockHashIndexes);

        render(<SearchForm />);

        expect(await screen.findByText('index1:')).toBeInTheDocument();
        expect(await screen.findByText('index2:')).toBeInTheDocument();
        expect(screen.getByPlaceholderText('Enter index1')).toBeInTheDocument();
        expect(screen.getByPlaceholderText('Enter index2')).toBeInTheDocument();
    });

    it('displays loading state', async () => {
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue([]);
        vi.mocked(searchApi.searchData).mockImplementation(() => new Promise(() => { }));
        
        render(<SearchForm />);

        const button = screen.getByText('Search');
        await waitFor(() => {
            fireEvent.click(button);
        });

        expect(screen.getByText('Searching data...')).toBeInTheDocument();
    });

    it('displays search results', async () => {
        const mockSearchResults: SearchResponse = [
            {
                name: "Entity test",
                tag: 'test-tag',
                payloadJson: '{ "key1": "value1", "key2": "value2" }',
            }
        ];

        vi.mocked(searchApi.searchData).mockResolvedValue(mockSearchResults);

        render(<SearchForm />);

        const button = screen.getByText('Search');
         await waitFor(() => {
            fireEvent.click(button);
        });

        expect(await screen.findByText('Entity test')).toBeInTheDocument();
        expect(screen.queryByText('test-tag')).not.toBeInTheDocument();
        expect(await screen.findByText('key1:')).toBeInTheDocument();
        expect(await screen.findByText('value1')).toBeInTheDocument();
        expect(await screen.findByText('key2:')).toBeInTheDocument();
        expect(await screen.findByText('value2')).toBeInTheDocument();
    });

    it('displays error message on search failure', async () => {
        vi.mocked(searchApi.searchData).mockRejectedValue(new Error('API Error'));

        render(<SearchForm />);

        const button = screen.getByText('Search');
        await waitFor(() => {
            fireEvent.click(button);
        });

        expect(await screen.findByText('Error fetching search results: API Error')).toBeInTheDocument();
    });

    it('updates input values and sends them to the API on search', async () => {
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(['username']);
        const spySearch = vi.mocked(searchApi.searchData).mockResolvedValue([]);

        render(<SearchForm />);

        const input = await screen.findByPlaceholderText('Enter username') as HTMLInputElement;

        fireEvent.change(input, { target: { value: 'JohnDoe' } });

        expect(input.value).toBe('JohnDoe');

        const button = screen.getByText('Search');
        fireEvent.click(button);

        await waitFor(() => {
            expect(spySearch).toHaveBeenCalledWith({ username: 'JohnDoe' });
        });
    });

    it('collects data from multiple inputs for the search request', async () => {
        vi.mocked(searchApi.getHashIndexes).mockResolvedValue(['firstName', 'lastName']);
        const spySearch = vi.mocked(searchApi.searchData).mockResolvedValue([]);

        render(<SearchForm />);

        const inputFirst = await screen.findByPlaceholderText('Enter firstName');
        const inputLast = await screen.findByPlaceholderText('Enter lastName');

        fireEvent.change(inputFirst, { target: { value: 'Alice' } });
        fireEvent.change(inputLast, { target: { value: 'Wonderland' } });

        fireEvent.click(screen.getByText('Search'));

        await waitFor(() => {
            expect(spySearch).toHaveBeenCalledWith({
                firstName: 'Alice',
                lastName: 'Wonderland'
            });
        });
    });

    it('displays error message on hash indexes fetch failure', async () => {
        vi.mocked(searchApi.getHashIndexes).mockRejectedValue(new Error('Hash Indexes API Error'));

        render(<SearchForm />);

        expect(await screen.findByText('Error fetching hash indexes: Hash Indexes API Error')).toBeInTheDocument();
    });
});