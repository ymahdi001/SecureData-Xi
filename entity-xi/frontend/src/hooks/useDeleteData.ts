import { useState } from 'react';
import { dataApi } from '../services/dataApi';

/**
 * Custom hook to handle the deletion of data using the dataApi service.
 * This hook manages the state of the deletion process, including any errors and the response message.
 * 
 * @returns An object containing the handleDeleteData function to initiate the deletion, a boolean indicating if the deletion is in progress, any error message, and the response message from the API.
 */
export const useDeleteData = () => {
    const { deleteData } = dataApi;
    const [errorDelete, setError] = useState<string | null>(null);
    const [isDeleting, setIsDeleting] = useState(false);
    const [message, setMessage] = useState<string | null>(null);

    /**
     * Handles the deletion of data by sending a request to the backend API with the provided tag.
     * @param tag delete the data associated with the tag
     */
    const handleDeleteData = async (tag: string) => {
        setIsDeleting(true);
        setError(null);
        setMessage(null);
        try {
            const response = await deleteData(tag);
            setMessage(response.message);
        } catch (error: unknown) {
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        } finally {
            setIsDeleting(false);
        }
    };

    return { handleDeleteData, isDeleting, errorDelete, message };
}