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

/**
 * This type defines the structure of a parsed file, which is an array of records,
 * where each record is an object with string keys and string values.
 */
export type ParsedFile = Record<string, string>[];

/**
 * This interface defines the structure of a deposit data request, 
 * which includes a list of non-encrypted data and a tag.
 */
export interface DepositDataRequest {
    listNonEncryptedData: ParsedFile;
    tag: string;
}

export interface DepositDataResponse {
    message: string;
}

/**
 * This interface defines the structure of a delete data response, 
 * which includes a message indicating the result of the deletion operation.
 */
export interface DeleteDataResponse {
    message: string;
}

/**
 * This type defines the structure of a distinct tag response, which is an array of strings representing distinct tags.
 */
export type DistinctTagResponse = string[];



