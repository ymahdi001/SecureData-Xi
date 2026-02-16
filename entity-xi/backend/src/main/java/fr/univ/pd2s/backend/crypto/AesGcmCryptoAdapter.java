package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.exception.CryptoException;
import fr.univ.pd2s.backend.model.EncryptionResult;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * AES-GCM implementation of {@link SymmetricCryptoService}.
 *
 * <p>Provides authenticated symmetric encryption for JSON payloads using AES in GCM mode as part of
 * the hybrid encryption architecture.
 */
@Service
@RequiredArgsConstructor
public class AesGcmCryptoAdapter implements SymmetricCryptoService {
  private static final SecureRandom secureRandom = new SecureRandom();

  private final RsaCryptoAdapter rsaEncryptor;

  /** Cipher transformation used for AES-GCM. */
  private static final String TRANSFORMATION = "AES/GCM/NoPadding";

  /** AES key size in bits. */
  private static final int KEY_SIZE = 256;

  /** Recommended IV size for AES-GCM (in bytes). */
  private static final int IV_SIZE = 12;

  /** Authentication tag length (in bits). */
  private static final int TAG_LENGTH = 128;

  /** GCM IV length (in bytes). */
  private static final int GCM_IV_LENGTH = 12;

  private static final String ALGORITHM = "AES";

  /**
   * Generates a new random AES symmetric key.
   *
   * @return a newly generated AES key
   * @throws CryptoException if key generation fails
   */
  @Override
  public SymmetricKey generateKey() throws CryptoException {
    try {
      KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
      keyGenerator.init(KEY_SIZE);
      SecretKey secretKey = keyGenerator.generateKey();

      return new AesKeyAdapter(secretKey);

    } catch (NoSuchAlgorithmException e) {
      throw new CryptoException("Failed to generate AES key", e);
    }
  }

  /**
   * Encrypts a JSON payload using AES-GCM with a randomly generated IV.
   *
   * <p>This method is part of a hybrid encryption workflow: 1 Generates a random IV for AES-GCM 2
   * Encrypts the payload using AES/GCM/NoPadding 3 Produces a 128-bit authentication tag included
   * in the ciphertext 4 Encrypts the AES key itself using RSA (hybrid encryption)
   *
   * <p>For reference and explanation of the hybrid functionality: <a
   * href="https://devtut.github.io/java/rsa-encryption.html">Hybrid encryption example with GCM and
   * OAEP </a>
   *
   * @param plainText the JSON payload in clear text
   * @param key the symmetric AES key used for encryption
   * @return {@link EncryptionResult} containing: - Base64-encoded AES/GCM ciphertext + tag -
   *     Base64-encoded RSA-encrypted AES key - Base64-encoded IV
   * @throws CryptoException if AES encryption or RSA key encryption fails
   */
  @Override
  public EncryptionResult encrypt(String plainText, SymmetricKey key) throws CryptoException {
    try {
      // Extract the underlying SecretKey from the symmetric key adapter
      SecretKey aesKey = key.getSecretKey();

      // Generate a fresh IV (nonce) for AES-GCM
      byte[] iv = generateIv();

      // Initialize AES/GCM cipher instance
      Cipher cipher = Cipher.getInstance(TRANSFORMATION);

      // Define GCM parameters: tag length (authentication tag) and IV
      GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);
      cipher.init(Cipher.ENCRYPT_MODE, aesKey, spec);

      // Encrypt the payload, producing ciphertext + authentication tag
      byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

      // Encode ciphertext as Base64 for safe storage/transmission
      String encryptedPayload = Base64.getEncoder().encodeToString(cipherText);

      // Encrypt the AES key with RSA to protect the symmetric key
      String encryptedKs = rsaEncryptor.encryptKey(key);

      // Encode IV as Base64 for transmission with payload
      String ivBase64 = Base64.getEncoder().encodeToString(iv);

      // Return all components in a structured result object
      return new EncryptionResult(
          encryptedPayload, // AES/GCM ciphertext + tag
          encryptedKs, // RSA-encrypted AES key
          ivBase64 // IV used for AES/GCM
          );
    } catch (Exception e) {
      // Wrap any low-level exceptions in a domain-specific CryptoException
      throw new CryptoException("Failed to encrypt payload with AES-GCM", e);
    }
  }

  private byte[] generateIv() {
    byte[] iv = new byte[IV_SIZE];
    secureRandom.nextBytes(iv);

    return iv;
  }
}
