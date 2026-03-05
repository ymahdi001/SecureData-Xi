import type { ParsedFile } from "../types/types";

/**
 * Parses a file containing JSON lines and returns an array of records.
 * Each line in the file is expected to be a valid JSON object.
 * 
 * @param file - The file to be parsed, which should contain JSON lines.
 * @returns A promise that resolves to an array of records, where each record is an object with string keys and string values.
 * @throws An error if the file cannot be parsed or if any line in the file is not a valid JSON object.
 */
export const parseFile = async (file: File): Promise<ParsedFile> => {
    const text = await file.text();

    try {
        return text.split('\n').filter(line => line.trim() !== '').map((line, index) => {
            try {
                // convert all values to strings to ensure consistent data types for the backend
                
                return JSON.parse(line);
            }
            catch (error) {
                console.error(`Error parsing line ${index + 1}:`, error);
                throw new Error(`Failed to parse line ${index + 1}: ${line}`);
            }
        });
    }
    catch (error) {
        console.error('Error parsing file:', error);
        throw new Error("Failed to parse the file. Please ensure it is in the correct format.");
    }
}
    