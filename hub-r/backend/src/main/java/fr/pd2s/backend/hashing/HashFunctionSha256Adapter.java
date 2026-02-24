package fr.pd2s.backend.hashing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.stereotype.Component;

/**
 * SHA-256 implementation of {@link HashFunction}.
 *
 * <p>Produces a lowercase hex-encoded SHA-256 digest of the input string. The encoding is
 * UTF-8 and the output format is consistent with the one produced by Xi nodes, ensuring that
 * hashes computed on the R side can be matched against stored index hashes on Xi.
 */
@Component
public class HashFunctionSha256Adapter implements HashFunction {

  private static final String ALGORITHM = "SHA-256";

  /**
   * {@inheritDoc}
   *
   * @throws IllegalStateException if SHA-256 is unavailable (should never happen on a JVM)
   */
  @Override
  public String hash(String clearValue) {
    try {
      MessageDigest digest = MessageDigest.getInstance(ALGORITHM); 
      byte[] hashBytes = digest.digest(clearValue.getBytes(StandardCharsets.UTF_8));
      return bytesToHex(hashBytes);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 algorithm not available", e);
    }
  }

  private static String bytesToHex(byte[] bytes) {
    StringBuilder sb = new StringBuilder(bytes.length * 2);
    for (byte b : bytes) {
      sb.append(String.format("%02x", b));
    }
    return sb.toString();
  }
}
