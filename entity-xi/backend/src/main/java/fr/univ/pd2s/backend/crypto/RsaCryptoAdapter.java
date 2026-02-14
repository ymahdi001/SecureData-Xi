package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.exception.CryptoException;
import java.security.PublicKey;
import java.util.Base64;
import javax.crypto.Cipher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * RSA-based implementation of {@link RsaCryptoService}.
 *
 * <p>Provides asymmetric encryption for symmetric AES keys as part of the hybrid encryption
 * workflow. Only the holder of the corresponding private key (entity R) can decrypt the AES key.
 */
@Service
@RequiredArgsConstructor
public class RsaCryptoAdapter implements RsaCryptoService {
  private static final String TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

  // "RSA/ECB/PKCS1Padding"

  /** RSA public key of entity R used to encrypt symmetric AES keys. */
  private final PublicKey rsaPublicKey;

  /**
   * Encrypts a symmetric AES key using RSA.
   *
   * <p>The method encrypts the AES key wrapped in a {@link SymmetricKey}. The implementation should
   * use a secure padding scheme (e.g., RSA-OAEP) and return a Base64-encoded string of the
   * encrypted key.
   *
   * @param key the symmetric AES key to encrypt
   * @return Base64-encoded encrypted key
   * @throws CryptoException if encryption fails
   */
  @Override
  public String encryptKey(SymmetricKey key) {
    try {
      Cipher cipher = Cipher.getInstance(TRANSFORMATION);
      cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);

      byte[] encrypted = cipher.doFinal(key.getBytes());

      return Base64.getEncoder().encodeToString(encrypted);
    } catch (Exception exp) {
      throw new CryptoException("Unable to encrypt symmetric key using RSA", exp);
    }
  }
}
