package fr.univ.pd2s.backend.config;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RsaConfig {
  @Value("${rsa.public-key}")
  private String PUBLIC_KEY_BASE64;

  @Bean
  public PublicKey rsaPublicKey() throws Exception {
    byte[] keyBytes = Base64.getDecoder().decode(PUBLIC_KEY_BASE64);
    X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePublic(spec);
  }
}
