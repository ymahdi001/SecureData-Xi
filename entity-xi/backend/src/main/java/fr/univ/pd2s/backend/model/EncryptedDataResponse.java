package fr.univ.pd2s.backend.model;

/**
 * Represents the result of encrypting a JSON payload using hybrid encryption (AES + RSA).
 *
 * <p>Contains all the information required for entity R to decrypt and verify the data:
 *
 * <ul>
 *   <li>{@code encryptedPayload} — AES-encrypted JSON data.
 *   <li>{@code encryptedKs} — AES key encrypted with R's RSA public key.
 *   <li>{@code iv} — initialization vector used for AES-GCM encryption.
 *   <li>{@code tag} — authentication tag from AES-GCM for integrity verification.
 * </ul>
 */
public record EncryptedDataResponse(
    String encryptedPayload, String encryptedKs, String iv, String tag) {}
