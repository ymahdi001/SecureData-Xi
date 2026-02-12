package fr.univ.pd2s.backend.config;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RsaConfig {
  // @Value("${rsa.public-key}") //TODO supprime cet valeur
  private final String PUBLIC_KEY_BASE64 =
      "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAjmOeMbA+NaZkih2kJj1d1AIHu921P4n4DJWESY+buLFWBjJXWdpBRqhtN1NLwUCUunPBxLJEk9HRnbJcxWDBWQF8q2sV+ytnZ0xUYtMBTXsDRhvSF4MnNJ4HLMNEW6SmH7+tn9cw1bPflvFsbHnEZ5D+SHrlnE03xKXYEo/J1Hj89Lbu4TM1V5l7WTcEFh5wl6jhPHAq0n70/4ZZwVyzb/yV0g5QWuzwdTeC86PIsUOOVc5tK+nvGlT63MwjS2InkQdK5/zltvbiMJ8HbFsY73T2545afOP3vVIJHZii5WHRXUx3kj3HoL12aUo+2geSQJDOSNve4BH1HQhRFb+OywIDAQAB";

  @Bean
  public PublicKey rsaPublicKey() throws Exception {
    byte[] keyBytes = Base64.getDecoder().decode(PUBLIC_KEY_BASE64);
    X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePublic(spec);
  }
}
