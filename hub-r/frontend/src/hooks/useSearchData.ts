import { useState } from "react";
import { searchApi } from "../services/searchApi";
import type { SearchRequest, SearchResponse } from "../types/types";

/**
 * This hook provides a way to search data from the backend API and manage the state of the search results and any errors that may occur during the search process.
 * @return An object containing the search results, any error message, and a function to perform the search with the given query attributes.
 */
export const useSearchData = () => {
    const { searchData } = searchApi;
    const [searchResults, setSearchResults] = useState<SearchResponse>([]);
    const [error, setError] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    
    const fetchSearchResults = async (queryAttributes: SearchRequest) => {
        try {
            setError(null);
            setIsLoading(true);
            const filteredQuery = Object.fromEntries(
                Object.entries(queryAttributes).filter(([, value]) => value !== "" && value !== null && value !== undefined)
            );
            const response = await searchData(filteredQuery);
            setSearchResults(response);
        } catch (error: unknown) {
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        } finally {
            setIsLoading(false);
        }
    };

    return { searchResults, error, isLoading, fetchSearchResults };
}