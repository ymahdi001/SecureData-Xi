import type { DeleteDataResponse, DepositDataRequest, DepositDataResponse, DistinctTagsResponse } from '../types/types';
import { api } from './api';

const apiInstance = api();

/**
 * This service provides functions to interact with the backend API for depositing data and deleting data.
 * 
 * @returns An object containing the depositData and deleteData functions for making API requests related to data deposition and deletion operations.
 */
export const dataApi = {
    /**
     * Deposits data by making a POST request to the backend API with the provided deposit data.
     * @param depositData - The data to be deposited, including a list of non-encrypted data and a tag.
     * @returns A promise that resolves to the response from the API after depositing the data.
     */
    depositData: async (depositData: DepositDataRequest): Promise<DepositDataResponse> => {
        const response = await apiInstance.postData<DepositDataResponse>('/deposit', depositData);
        return response;
    },

    /**
     * Deletes data by making a DELETE request to the backend API with the provided tag.
     * @param tag - The tag associated with the data to be deleted.
     * @returns A promise that resolves to the response from the API after deleting the data.
     */
    deleteData: async (tag: string): Promise<DeleteDataResponse> => {
        const response = await apiInstance.del<DeleteDataResponse>('/data/' + tag, null);
        return response;
    },

    /**
     * Retrieves a list of distinct tags from the backend API by making a GET request.
     * @returns A promise that resolves to an array of distinct tags retrieved from the API.
     */
    getDistinctTags: async (): Promise<string[]> => {
        const response = await apiInstance.get<DistinctTagsResponse>('/tags');
        return response.tags;
    }
}