package fr.pd2s.backend.service;

import fr.pd2s.backend.model.ReceivedData;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class DecryptionService {

  private static final String RSA_TRANSFORMATION = "RSA/ECB/PKCS1Padding";
  private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
  private static final int GCM_TAG_LENGTH = 128;

  /**
   * Decrypts the ReceivedData object
   *
   * @param data
   * @param privateKeyContent
   * @return
   * @throws Exception
   */
  public String decryptData(ReceivedData data, String privateKeyContent) throws Exception {

    // Load Private Key from String
    PrivateKey privateKey = loadPrivateKey(privateKeyContent);

    // --------------------------------------
    // STEP A: Decrypt the Session Key (RSA)
    // --------------------------------------
    Cipher rsaCipher = Cipher.getInstance(RSA_TRANSFORMATION);
    rsaCipher.init(Cipher.DECRYPT_MODE, privateKey);

    byte[] encryptedKsBytes = Base64.getDecoder().decode(data.getEncryptedKs());
    byte[] sessionKeyBytes = rsaCipher.doFinal(encryptedKsBytes);

    SecretKey sessionKey = new SecretKeySpec(sessionKeyBytes, "AES");

    // --------------------------------------
    // STEP B: Decrypt the Payload (AES-GCM)
    // --------------------------------------
    Cipher aesCipher = Cipher.getInstance(AES_TRANSFORMATION);

    byte[] ivBytes = Base64.getDecoder().decode(data.getIv());
    byte[] encryptedPayloadBytes = Base64.getDecoder().decode(data.getEncryptedPayload());

    GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, ivBytes);

    aesCipher.init(Cipher.DECRYPT_MODE, sessionKey, spec);

    byte[] decryptedBytes = aesCipher.doFinal(encryptedPayloadBytes);

    return new String(decryptedBytes, StandardCharsets.UTF_8);
  }

  /**
   * Return the PrivateKey of R
   *
   * @param privateKeyBase64
   * @return
   * @throws Exception
   */
  private PrivateKey loadPrivateKey(String privateKeyBase64) throws Exception {
    byte[] keyBytes = Base64.getDecoder().decode(privateKeyBase64);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePrivate(spec);
  }
}
