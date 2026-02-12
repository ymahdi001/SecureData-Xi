package fr.pd2s.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import fr.pd2s.backend.model.ReceivedData;
import fr.pd2s.backend.service.DecryptionService;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DecryptionServiceTest {

  @Autowired private DecryptionService decryptionService;

  @Test
  void testEndToEndDecryption() throws Exception {
    System.out.println("1. Generating RSA keys for hub-r (Receiver)...");
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    keyPairGen.initialize(2048);
    KeyPair hubKeyPair = keyPairGen.generateKeyPair();

    // Convert Private Key to String (simulating storage/loading)
    String privateKeyStr = Base64.getEncoder().encodeToString(hubKeyPair.getPrivate().getEncoded());

    String originalSecretMessage = "This message should be encrypted correctly!";
    System.out.println("2. Entity Xi encrypts the message: {\n" + originalSecretMessage + "\n}");

    // Simulate the remote encryption process
    ReceivedData receivedData = simulateXiEncryption(originalSecretMessage, hubKeyPair.getPublic());

    System.out.println("3. Hub-R received a message and attempts to decrypt it...");
    System.out.println("receivedData : {\n" + receivedData + "\n}");
    String decryptedMessage = decryptionService.decryptData(receivedData, privateKeyStr);

    System.out.println("decryptedMessage : {\n" + decryptedMessage + "\n}");

    assertNotNull(decryptedMessage);
    assertEquals(
        originalSecretMessage,
        decryptedMessage,
        "The decrypted message should be identical to the original.");
  }

  /** Helper method to simulate the external entity (Xi) encryption logic. */
  private ReceivedData simulateXiEncryption(String plainText, PublicKey hubPublicKey)
      throws Exception {
    // Generate AES Session Key
    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
    keyGen.init(256);
    SecretKey sessionKey = keyGen.generateKey();

    // Generate IV
    byte[] iv = new byte[12];
    new java.security.SecureRandom().nextBytes(iv);

    // Encrypt Payload with AES-GCM
    Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
    aesCipher.init(Cipher.ENCRYPT_MODE, sessionKey, new GCMParameterSpec(128, iv));
    byte[] encryptedPayload = aesCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

    // Encrypt Session Key with RSA (Public Key of hub-r)
    Cipher rsaCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
    rsaCipher.init(Cipher.ENCRYPT_MODE, hubPublicKey);
    byte[] encryptedSessionKey = rsaCipher.doFinal(sessionKey.getEncoded());

    // Build the Data Transfer Object
    return ReceivedData.builder()
        .encryptedKs(Base64.getEncoder().encodeToString(encryptedSessionKey))
        .encryptedPayload(Base64.getEncoder().encodeToString(encryptedPayload))
        .iv(Base64.getEncoder().encodeToString(iv))
        .build();
  }
}
