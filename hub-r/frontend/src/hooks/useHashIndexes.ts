import { useCallback, useState } from "react";
import { searchApi } from "../services/searchApi";
import type {
    HashIndexGroupsResponse,
    HashIndexLabelsResponse,
    HashIndexesResponse,
} from "../types/types";

/**
 * This hook provides a way to fetch hash indexes from the backend API and manage the state of the fetched data and any errors that may occur during the fetch process.
 * 
 * @return An object containing the hash indexes, any error message, and a function to fetch the hash indexes from the API.
 */
export const useHashIndexes = () => {
    const { getHashIndexes, getHashIndexLabels, getHashIndexGroups } = searchApi;
    const [hashIndexes, setHashIndexes] = useState<HashIndexesResponse>([]);
    const [hashIndexLabels, setHashIndexLabels] = useState<HashIndexLabelsResponse>([]);
    const [hashIndexGroups, setHashIndexGroups] = useState<HashIndexGroupsResponse>([]);
    const [error, setError] = useState<string | null>(null);

    const fetchHashIndexes = useCallback(async () => {
        try {
            setError(null);
            const [indexes, labels, groups] = await Promise.all([
                getHashIndexes(),
                getHashIndexLabels().catch(() => [] as HashIndexLabelsResponse),
                getHashIndexGroups().catch(() => [] as HashIndexGroupsResponse),
            ]);
            setHashIndexes(indexes);
            setHashIndexLabels(labels);
            setHashIndexGroups(groups);
        } catch (error: unknown) {
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        }
    }, []);

    return { hashIndexes, hashIndexLabels, hashIndexGroups, error, fetchHashIndexes };
}