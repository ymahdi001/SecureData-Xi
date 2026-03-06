package fr.pd2s.backend.config;

import fr.pd2s.backend.model.User;
import fr.pd2s.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

@Configuration
public class AdminInitializer {

  @Value("${admin.username:}")
  private String adminUsername;

  @Value("${admin.password:}")
  private String adminPassword;

  @Bean
  CommandLineRunner initializeAdmin(
      UserRepository userRepository, PasswordEncoder passwordEncoder) {
    return args -> createDefaultAdmin(userRepository, passwordEncoder);
  }

  private void createDefaultAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    if (!StringUtils.hasText(adminUsername) || !StringUtils.hasText(adminPassword)) {
      throw new IllegalStateException(
          "❌ Admin username or password not set in application.properties. Application will stop.");
    }
    if (userRepository.count() == 0) {
      User admin =
          User.builder()
              .username(adminUsername)
              .password(passwordEncoder.encode(adminPassword))
              .build();
      userRepository.save(admin);
      System.out.println("✅ Default admin created: ");
    }
  }
}
