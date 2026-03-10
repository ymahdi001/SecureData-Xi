package fr.pd2s.backend.config;

import fr.pd2s.backend.exception.ConfigurationException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Provides Hub R's RSA private key bean for decryption of AES keys. */
@Configuration
public class DecryptConfig {

  @Value("${rsa.private-key:}")
  private String privateKeyBase64;

  @Bean
  public PrivateKey privateKey() throws Exception {
    if (privateKeyBase64 == null || privateKeyBase64.isBlank()) {
      throw new ConfigurationException("RSA private key is not configured!");
    }
    byte[] keyBytes = Base64.getDecoder().decode(privateKeyBase64);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
    return KeyFactory.getInstance("RSA").generatePrivate(spec);
  }
}
