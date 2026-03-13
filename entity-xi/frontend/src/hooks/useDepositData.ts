import { useState } from 'react';
import { dataApi } from '../services/dataApi';
import { parseFile } from '../services/parseFile';
import type { DepositDataRequest, ParsedFile } from '../types/types';

/**
 * This interface defines the properties expected by the useDepositData hook, which includes a setFile function to update the file state in the component using this hook.
 */
interface DepositDataHookProps {
    setFile: React.Dispatch<React.SetStateAction<File | null>>;
}

/**
 * Custom hook to handle the deposit of data using the dataApi service.
 * This hook manages the state of the deposit process, including any errors and the response message.
 * 
 * @returns An object containing the handleDepositData function to initiate the deposit, a boolean indicating if the deposit is in progress, any error message, and the response message from the API.
 */
export const useDepositData = ({ setFile }: DepositDataHookProps) => {
    const { depositData } = dataApi;
    const [error, setError] = useState<string | null>(null);
    const [isDepositing, setIsDepositing] = useState(false);
    const [message, setMessage] = useState<string | null>(null);

    /**
     * Handles the deposit of data by parsing the provided file and sending the data in chunks to the backend API.
     * @param file - The file containing the data to be deposited, expected to be in NDJSON format.
     * @param tag - The tag associated with the data being deposited.
     */
    const handleDepositData = async (file: File, tag: string) => {
        setIsDepositing(true);
        setError(null);
        try {
            const listNonEncryptedData = await parseFile(file);
            if (listNonEncryptedData.length === 0) {
                setError('The file is empty or contains invalid data. Please provide a valid NDJSON file.');
                return;
            }
            await sendDataInChunks(listNonEncryptedData, tag);
            setMessage('Data deposited successfully');
            setFile(null);
        } catch (error: unknown) {
            setFile(null);
            setError(error instanceof Error ? error.message : "An unknown error occurred");
        } finally {
            setIsDepositing(false);
        }
    };
    
    /**
     * Sends the parsed data to the backend API in chunks to avoid overwhelming the server with large requests.
     */
    const sendDataInChunks = async (data: ParsedFile, tag: string) => { 
        const CHUNK_SIZE = 5000;
        const totalChunks = Math.ceil(data.length / CHUNK_SIZE);

        for (let i = 0; i < totalChunks; i++) {
            const start = i * CHUNK_SIZE;
            const end = Math.min(start + CHUNK_SIZE, data.length);
            const chunk = data.slice(start, end);
            const depositDataRequest: DepositDataRequest = { listNonEncryptedData: chunk, tag };
            await depositData(depositDataRequest);
        }
    }

    return { handleDepositData, isDepositing, error, message };
}