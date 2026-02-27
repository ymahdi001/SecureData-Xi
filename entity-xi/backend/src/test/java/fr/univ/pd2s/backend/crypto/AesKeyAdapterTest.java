package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.*;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;

class AesKeyAdapterTest {

  @Test
  void testGetBytesAndSecretKey() throws Exception {
    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
    keyGen.init(256);
    SecretKey secretKey = keyGen.generateKey();

    AesKeyAdapter adapter = new AesKeyAdapter(secretKey);

    assertArrayEquals(secretKey.getEncoded(), adapter.getBytes());
    assertEquals(secretKey, adapter.getSecretKey());
  }
}
