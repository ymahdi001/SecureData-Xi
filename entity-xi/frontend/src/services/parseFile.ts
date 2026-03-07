import type { ParsedFile } from "../types/types";


/**
 * Converts all values of an object to strings. If a value is null, undefined, or an empty string, the key is removed from the object. 
 * This function is used to ensure that all values in the parsed data are strings before sending them to the backend API.
 * 
 * @param obj the object whose values need to be converted to strings. The function iterates through each key-value pair in the object, converting non-null and non-empty values to strings. If a value is null, undefined, or an empty string, the key is deleted from the object.
 * @returns the modified object with all values converted to strings and any keys with null, undefined, or empty string values removed.
 */
const convertValuesToStrings = (obj: Record<string, unknown>): Record<string, string> => {
    Object.keys(obj).forEach(key => {
        if (obj[key] !== null && obj[key] !== undefined && obj[key] !== '') {
            obj[key] = String(obj[key]);
        }
        else {
            delete obj[key];
        }
    });
    return obj as Record<string, string>;
}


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
                const parsed = JSON.parse(line);
                return convertValuesToStrings(parsed);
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
    