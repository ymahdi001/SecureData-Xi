package fr.pd2s.backend.model;

/**
 * Represents a decrypted payload returned by Hub R.
 *
 * <p>Contains the original tag from the batch and the decrypted JSON payload.
 */
public record DecryptedDataResponse(

    /** Tag from the original batch */
    String tag,

    /** Decrypted JSON payload */
    String payloadJson) {}
