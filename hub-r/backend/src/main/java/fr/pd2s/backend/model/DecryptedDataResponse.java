package fr.pd2s.backend.model;

/**
 * Represents a decrypted payload returned by Hub R.
 *
 * <p>Contains the original tag and source from the batch and the decrypted JSON payload.
 */
public record DecryptedDataResponse(

    /** Tag from the original batch */
    String tag,

    /** The domain name or IP of the Xi the data is from */
    String origin,

    /** Decrypted JSON payload */
    String payloadJson) {}
