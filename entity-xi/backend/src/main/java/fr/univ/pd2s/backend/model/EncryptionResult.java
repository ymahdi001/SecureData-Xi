package fr.univ.pd2s.backend.model;

/**
 * Represents the result of encrypting a JSON payload with hybrid encryption (AES + RSA).
 *
 * <p>Contains all the information needed for entity R to decrypt the data:
 *
 * <ul>
 *   <li>{@code encryptedPayload} — AES-encrypted JSON data.
 *   <li>{@code encryptedKs} — AES key encrypted with R's RSA public key.
 *   <li>{@code iv} — initialization vector used for AES-GCM encryption.
 * </ul>
 */
public record EncryptionResult(String encryptedPayload, String encryptedKs, String iv) {}
