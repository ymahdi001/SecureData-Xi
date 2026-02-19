package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univ.pd2s.backend.model.EncryptionResult;

public class CryptoIntegrationTest {
    private RsaCryptoAdapter rsaAdapter;
    private SymmetricCryptoService aesAdapter;
  
    private PrivateKey privateKey;

    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final int TAG_LENGTH = 128;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair keyPair = kpg.generateKeyPair();
        rsaAdapter = new RsaCryptoAdapter(keyPair.getPublic());
        privateKey = keyPair.getPrivate();

        aesAdapter = new AesGcmCryptoAdapter(rsaAdapter);
    }
    
    @Test
    void testEncryptionDecryptionCycle() throws Exception {
        String originalData = "{\"message\":\"Hello World\"}";
        SymmetricKey aesKey = aesAdapter.generateKey();

        // Encrypt the data
        EncryptionResult encryptionResult = aesAdapter.encrypt(originalData, aesKey);
        assertNotNull(encryptionResult);
        assertNotNull(encryptionResult.encryptedPayload());
        assertNotNull(encryptionResult.encryptedKs());
        assertNotNull(encryptionResult.iv());
        
        // Decrypt the AES key using RSA private key
        Cipher rsaDecrypter = Cipher.getInstance(RSA_TRANSFORMATION);
        rsaDecrypter.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] encryptedKeyBytes = Base64.getDecoder().decode(encryptionResult.encryptedKs());
        byte[] aesKeyBytes = rsaDecrypter.doFinal(encryptedKeyBytes);

        // Decrypt the payload using AES key and IV
        Cipher aesDecrypter = Cipher.getInstance(AES_TRANSFORMATION);
        byte[] iv = Base64.getDecoder().decode(encryptionResult.iv());
        GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, iv);
        // cipher init with AES key and GCM parameters
        SecretKey secretKeySpec = new SecretKeySpec(aesKeyBytes, "AES");
        aesDecrypter.init(Cipher.DECRYPT_MODE, secretKeySpec, gcmSpec);

        byte[] decryptedBytes = aesDecrypter.doFinal(Base64.getDecoder().decode(encryptionResult.encryptedPayload()));
        String decryptedData = new String(decryptedBytes, StandardCharsets.UTF_8);

        assertNotNull(decryptedData);
        assertEquals(originalData, decryptedData);
    }

}
