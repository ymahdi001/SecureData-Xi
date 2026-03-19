import { useCallback, useState } from 'react';
import { dataApi } from '../services/dataApi';

/**
 * Custom hook to fetch distinct tags from the backend API using the dataApi service.
 * This hook manages the state of the fetching process, including any errors and the loading state.
 * 
 * @returns An object containing the list of distinct tags, a function to fetch the tags, a boolean indicating if the fetch is in progress, and any error message.
 */
export const useDistinctTags = () => {
    const { getDistinctTags } = dataApi;
    const [tags, setTags] = useState<string[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);

    /**
     * Fetches the distinct tags from the backend API and updates the state accordingly. It handles loading and error states to provide feedback to the user.
     */
    const fetchDistinctTags = useCallback(async () => {
        setIsLoading(true);
        setError(null);
        setTags([]);
        try {
            const distinctTags = await getDistinctTags();
            setTags(distinctTags);
        } catch (error: unknown) {
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        } finally {
            setIsLoading(false);
        }
    }, [getDistinctTags]);

    return { tags, fetchDistinctTags, isLoading, error };
}