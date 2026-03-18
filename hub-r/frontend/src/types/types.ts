/**
 * This type defines the structure of a search request, which is a record (or dictionary) where the keys are strings and the values are also strings.
 * It represents the attributes that can be used for searching data in the backend.
 */
export type SearchRequest = Record<string, string>;

/**
 * This type defines the structure of the response for hash indexes, which is an array of strings representing the hash indexes.
 */
export type HashIndexesResponse = string[];

/**
 * Each inner array represents one search block generated from hash-index.hash-indexes config.
 */
export type HashIndexGroupsResponse = string[][];

/**
 * Labels returned by backend for dynamic field display in the UI.
 */
export type HashIndexLabelsResponse = string[];

/**
 * This interface defines the structure of the decrypted data returned in the search response, 
 * including a tag and a payloadJson string.
 */
export interface DecryptedData {
    name: string | null; // Not implemented in the backend yet, so the value is set to null for now.
    tag: string;
    payloadJson: string;
}

/**
 * This type defines the structure of the search response, which is an array of DecryptedData objects.
 * Each DecryptedData object contains a tag and a payloadJson string.
 */
export type SearchResponse = DecryptedData[];

/**
 * This interface defines the structure of an API error response, 
 * including the timestamp of the error, the error message, 
 * the HTTP status code, and a brief description of the error.
 */
export interface ApiError {
    timestamp: string;    
    message: string;
    status: number;
    error: string;
}