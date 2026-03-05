import { useState } from 'react';
import { dataApi } from '../services/dataApi';
import { parseFile } from '../services/parseFile';
import type { DepositDataRequest } from '../types/types';

/**
 * Custom hook to handle the deposit of data using the dataApi service.
 * This hook manages the state of the deposit process, including any errors and the response message.
 * 
 * @returns An object containing the handleDepositData function to initiate the deposit, a boolean indicating if the deposit is in progress, any error message, and the response message from the API.
 */
export const useDepositData = () => {
    const { depositData } = dataApi;
    const [error, setError] = useState<string | null>(null);
    const [isDepositing, setIsDepositing] = useState(false);
    const [message, setMessage] = useState<string | null>(null);

    const handleDepositData = async (file: File, tag: string) => {
        setIsDepositing(true);
        setError(null);
        try {
            const listNonEncryptedData = await parseFile(file);
            const depositDataRequest: DepositDataRequest = { listNonEncryptedData, tag };
            await depositData(depositDataRequest);
            setMessage("Data deposited successfully");
        } catch (error: unknown) {
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        } finally {
            setIsDepositing(false);
        }
    };
    
    return { handleDepositData, isDepositing, error, message };
}