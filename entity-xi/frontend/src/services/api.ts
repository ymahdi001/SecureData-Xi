import type { ApiError } from "../types/types";

const API_URL = '/api';

/**
 * This service provides functions to interact with the backend API for making GET and POST requests, including handling authentication tokens.
 * 
 * @returns An object containing the get and post functions for making API requests.
 */
export const api = () => {

    /**
     * Sets the headers for the API requests, including the Authorization header if a token is present in sessionStorage.
     * @returns The headers object for the API requests.
     */
    const getHeaders = () => {
        const token = sessionStorage.getItem('token');
        return {
            'Content-Type': 'application/json',
            ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        };
    };

    /**
     * Handles the response from the API, checking for errors and parsing the JSON data.
     * 
     * @param response - The response object from the fetch request.
     * @param responseJson - A boolean indicating whether to parse the response as JSON (default is true).
     * @returns A promise that resolves to the parsed JSON data if the response is successful, or throws an error if the response is not ok.
     */
    const handleResponse = async <T>(response: Response, responseJson: boolean = true): Promise<T> => {
        if (!response.ok) {
            const errorData: ApiError = await response.json();
            throw new Error(errorData.message || 'API request failed');
        }

        if (!responseJson) {
            return {} as T;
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
            headers: getHeaders(),
        });

        return handleResponse(response);
    };

    /**
     * Makes a POST request to the specified API endpoint with the provided body.
     * @param endpoint - The API endpoint to send the POST request to.
     * @param body - The data to be sent in the body of the POST request.
     * @param responseJson - A boolean indicating whether to parse the response as JSON (default is true).
     * @returns A promise that resolves to the parsed JSON data from the response.
     */
    const post = async <T>(endpoint: string, body: unknown, responseJson: boolean = true): Promise<T> => {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(body),
        });

        return handleResponse(response, responseJson);
    };

    /**
     * Makes a DELETE request to the specified API endpoint with the provided body.
     * @param endpoint - The API endpoint to send the DELETE request to.
     * @param body - The data to be sent in the body of the DELETE request.
     * @returns A promise that resolves to the parsed JSON data from the response.
     */
    const del = async <T>(endpoint: string, body: unknown): Promise<T> => {
        const response = await fetch(`${API_URL}${endpoint}`, {
            method: 'DELETE',
            headers: getHeaders(),
            body: JSON.stringify(body),
        });

        return handleResponse(response);
    };

    return { get, post, del };
}