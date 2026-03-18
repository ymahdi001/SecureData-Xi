import type {
    HashIndexGroupsResponse,
    HashIndexLabelsResponse,
    HashIndexesResponse,
    SearchRequest,
    SearchResponse,
} from "../types/types";
import { api } from "./api";

const apiInstance = api();

/**
 * This service provides functions to interact with the backend API for fetching hash indexes and searching data.
 * 
 * @returns An object containing the getHashIndexes and searchData functions for making API requests related to hash indexes and search operations.
 */
export const searchApi = {
    /**
     * Fetches the hash indexes from the backend API.
     * @returns A promise that resolves to the HashIndexesResponse containing the hash indexes data.
     */
    getHashIndexes: async (): Promise<HashIndexesResponse> => {
        const response = await apiInstance.get<HashIndexesResponse>('/hash-indexes');
        return response;
    },

    /**
     * Fetches display labels for hash index fields from the backend API.
     * @returns A map keyed by technical field name with display labels.
     */
    getHashIndexLabels: async (): Promise<HashIndexLabelsResponse> => {
        const response = await apiInstance.get<HashIndexLabelsResponse>('/hash-index-labels');
        return response;
    },

    /**
     * Fetches configured search groups from backend hash-index definitions.
     * @returns A list of groups where each group is a list of field keys.
     */
    getHashIndexGroups: async (): Promise<HashIndexGroupsResponse> => {
        const response = await apiInstance.get<HashIndexGroupsResponse>('/hash-index-groups');
        return response;
    },

    /**
     * Searches for data based on the provided query attributes by making a POST request to the backend API.
     * @param queryAttributes - The attributes to be used for searching data.
     * @returns A promise that resolves to the SearchResponse containing the search results.
     */
    searchData: async (queryAttributes: SearchRequest): Promise<SearchResponse> => {
        const response = await apiInstance.post<SearchResponse>('/search', queryAttributes);
        return response;
    }
}