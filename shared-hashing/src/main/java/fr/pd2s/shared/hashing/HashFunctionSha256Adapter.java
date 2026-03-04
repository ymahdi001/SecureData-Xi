package fr.pd2s.shared.hashing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256 implementation of {@link HashFunction}.
 *
 * <p>Produces a lowercase hex-encoded SHA-256 digest of the input string (UTF-8 encoded). The
 * output is consistent across Xi nodes and Hub-R, so that query hashes computed on the R side can
 * be matched against stored index hashes on Xi.
 */
public class HashFunctionSha256Adapter implements HashFunction {

  private static final String ALGORITHM = "SHA-256";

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
