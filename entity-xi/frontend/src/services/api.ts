import type { ApiError, DepositDataRequest } from "../types/types";

const API_URL = '/api';

/**
 * This service provides functions to interact with the backend API for making GET and POST requests, including handling authentication tokens.
 * 
 * @returns An object containing the get and post functions for making API requests.
 */
export const api = () => {
    const token = localStorage.getItem('token');

    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
    };

    /**
     * Handles the response from the API, checking for errors and parsing the JSON data.
     * 
     * @param response - The response object from the fetch request.
     * @returns A promise that resolves to the parsed JSON data if the response is successful, or throws an error if the response is not ok.
     */
    const handleResponse = async <T>(response: Response): Promise<T> => {
        if (!response.ok) {
            const errorData: ApiError = await response.json();
            throw new Error(errorData.message || 'API request failed');
        }
        return response.json();
    };

    /**
     * Makes a GET request to the specified API endpoint.
     * @param endpoint - The API endpoint to send the GET request to.
     * @returns A promise that resolves to the parsed JSON data from the response.
     */
    const get = async <T>(endpoint: string): Promise<T> => {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'GET',
            headers,
        });

        return handleResponse(response);
    };

    /**
     * Makes a POST request to the specified API endpoint with the provided body.
     * @param endpoint - The API endpoint to send the POST request to.
     * @param body - The data to be sent in the body of the POST request.
     * @returns A promise that resolves to the parsed JSON data from the response.
     */
    const post = async <T>(endpoint: string, body: unknown): Promise<T> => {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'POST',
            headers,
            body: JSON.stringify(body),
        });

        console.log(response);
        return handleResponse(response);
    };

    /**
     * Makes a POST request to the specified API endpoint with a custom body format for depositing data.
     * Should improve performance by avoiding the overhead of JSON.stringify on the entire body object, especially for large datasets.
     * The body is constructed by manually creating a JSON string that includes the list of non-encrypted data and the tag.
     * @param endpoint - The API endpoint to send the POST request to.
     * @param body - The DepositDataRequest object containing the list of non-encrypted data and the tag.
     * @returns A promise that resolves to the parsed JSON data from the response.
     */
    const postData = async <T>(endpoint: string, body: DepositDataRequest): Promise<T> => {
        const startTime = performance.now();
        const prefix = `{"listNonEncryptedData": [`;
        const suffix = `], "tag": "${body.tag}"}`;
        const jsonData = body.listNonEncryptedData.map(record => JSON.stringify(record)).join(',');
        const requestBody = prefix + jsonData + suffix;
        const endTime = performance.now();
        const blob = new Blob([requestBody], { type: 'application/json' });
        console.log(`Request body prepared in ${(endTime - startTime).toFixed(2)} ms, size: ${(blob.size / 1024).toFixed(2)} KB`);

        const response = await fetch(`${API_URL}${endpoint}`, {        
            method: 'POST',
            headers,
            body: blob,
        });
        console.log(response);
        return handleResponse(response);
    };

    const del = async <T>(endpoint: string, body: unknown): Promise<T> => {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'DELETE',
            headers,
            body: JSON.stringify(body),
        });

        return handleResponse(response);
    };

    return { get, post, del, postData };
}